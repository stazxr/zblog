package com.github.stazxr.zblog.util.parse;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.InitializerDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.UnaryExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.CatchClause;
import com.github.javaparser.ast.stmt.ForEachStmt;
import com.github.javaparser.ast.stmt.TryStmt;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.LambdaExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Java 源码行号分析工具。
 *
 * 根据指定 Java 文件和行号，分析对应的类、方法或成员变量。
 *
 * @author Sun Tao
 * @since 2026-11-20
 */
public class JavaCodeAnalyzer {

    private static final String MATCH_METHOD = "METHOD";
    private static final String MATCH_FIELD = "FIELD";
    private static final String MATCH_INITIALIZER = "INITIALIZER";

    private final JavaParser javaParser;

    public JavaCodeAnalyzer() {
        ParserConfiguration configuration = new ParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_8);
        this.javaParser = new JavaParser(configuration);
    }

    /**
     * 分析指定 Java 文件中的代码行。
     *
     * @param javaFilePath Java 文件绝对路径
     * @param lineNumber   行号，从 1 开始
     * @return 分析结果
     * @throws IOException 文件读取异常
     */
    public AnalysisResult analyze(String javaFilePath, int lineNumber) throws IOException {
        if (javaFilePath == null || javaFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Java 文件路径不能为空");
        }
        if (lineNumber < 1) {
            throw new IllegalArgumentException("行号必须大于 0");
        }

        File javaFile = new File(javaFilePath);
        if (!javaFile.isFile() || !javaFile.canRead()) {
            throw new IllegalArgumentException("Java 文件不存在或不可读取：" + javaFilePath);
        }

        ParseResult<CompilationUnit> parseResult = javaParser.parse(javaFile);
        if (!parseResult.getResult().isPresent()) {
            throw new IllegalArgumentException("Java 文件解析失败：" + parseResult.getProblems());
        }

        CompilationUnit cu = parseResult.getResult().get();
        if (lineNumber > cu.getTokenRange().map(r -> r.getEnd().getRange()
                .map(range -> range.end.line).orElse(0)).orElse(0)) {
            throw new IllegalArgumentException("行号超出 Java 文件范围");
        }

        TypeDeclaration<?> targetType = findTargetType(cu, lineNumber);
        if (targetType == null) {
            return AnalysisResult.empty();
        }

        String className = getClassName(cu, targetType);

        // 优先判断成员变量，避免字段初始化表达式被误认为方法。
        VariableDeclarator field = findTargetField(targetType, lineNumber);
        if (field != null) {
            return analyzeField(cu, targetType, field, className);
        }

        // 判断方法。
        MethodDeclaration method = findTargetMethod(targetType, lineNumber);
        if (method != null) {
            return AnalysisResult.method(className, method.getNameAsString());
        }

        // 判断构造方法。
        ConstructorDeclaration constructor = findTargetConstructor(targetType, lineNumber);
        if (constructor != null) {
            return AnalysisResult.method(className, "<init>");
        }

        // 判断初始化代码块。
        InitializerDeclaration initializer = findTargetInitializer(targetType, lineNumber);
        if (initializer != null) {
            return AnalysisResult.initializer(className,
                    initializer.isStatic() ? "<clinit>" : "<instance-init>");
        }

        return AnalysisResult.empty();
    }

    /**
     * 查找指定行所属的最内层类。
     */
    private TypeDeclaration<?> findTargetType(CompilationUnit cu, int line) {
        List<TypeDeclaration> types = cu.findAll(TypeDeclaration.class);
        TypeDeclaration<?> result = null;
        int minLength = Integer.MAX_VALUE;

        for (TypeDeclaration<?> type : types) {
            if (!containsLine(type, line)) {
                continue;
            }

            int length = getRangeLength(type);
            if (length < minLength) {
                minLength = length;
                result = type;
            }
        }
        return result;
    }

    /**
     * 查找行号对应的成员变量。
     */
    private VariableDeclarator findTargetField(TypeDeclaration<?> type, int line) {
        for (FieldDeclaration field : type.getFields()) {
            for (VariableDeclarator variable : field.getVariables()) {
                if (containsLine(variable, line) || containsLine(field, line)) {
                    return variable;
                }
            }
        }
        return null;
    }

    /**
     * 查找行号对应的方法。
     */
    private MethodDeclaration findTargetMethod(TypeDeclaration<?> type, int line) {
        MethodDeclaration result = null;
        int minLength = Integer.MAX_VALUE;

        for (MethodDeclaration method : type.getMethods()) {
            if (containsLine(method, line) && getRangeLength(method) < minLength) {
                result = method;
                minLength = getRangeLength(method);
            }
        }
        return result;
    }

    /**
     * 查找行号对应的构造方法。
     */
    private ConstructorDeclaration findTargetConstructor(TypeDeclaration<?> type, int line) {
        for (ConstructorDeclaration constructor : type.getConstructors()) {
            if (containsLine(constructor, line)) {
                return constructor;
            }
        }
        return null;
    }

    /**
     * 查找行号对应的初始化代码块。
     */
    private InitializerDeclaration findTargetInitializer(TypeDeclaration<?> type, int line) {
        for (BodyDeclaration<?> member : type.getMembers()) {
            if (member instanceof InitializerDeclaration) {
                InitializerDeclaration initializer = (InitializerDeclaration) member;
                if (containsLine(initializer, line)) {
                    return initializer;
                }
            }
        }
        return null;
    }

    /**
     * 分析成员变量被哪些方法使用。
     */
    private AnalysisResult analyzeField(CompilationUnit cu,
                                         TypeDeclaration<?> targetType,
                                         VariableDeclarator field,
                                         String className) {

        String fieldName = field.getNameAsString();
        Set<String> methods = new LinkedHashSet<>();

        // 扫描当前类及其内部类中的方法。
        for (MethodDeclaration method : targetType.findAll(MethodDeclaration.class)) {
            if (isFieldUsed(method, fieldName, targetType)) {
                String methodClass = getEnclosingClassName(cu, method);
                methods.add(methodClass + "#" + method.getNameAsString());
            }
        }

        // 扫描构造方法。
        for (ConstructorDeclaration constructor : targetType.findAll(ConstructorDeclaration.class)) {
            if (isFieldUsed(constructor, fieldName, targetType)) {
                String methodClass = getEnclosingClassName(cu, constructor);
                methods.add(methodClass + "#<init>");
            }
        }

        // 扫描初始化代码块。
        for (InitializerDeclaration initializer : targetType.findAll(InitializerDeclaration.class)) {
            if (isFieldUsed(initializer, fieldName, targetType)) {
                String methodClass = getEnclosingClassName(cu, initializer);
                methods.add(methodClass + "#" +
                        (initializer.isStatic() ? "<clinit>" : "<instance-init>"));
            }
        }

        return AnalysisResult.field(className, fieldName, new ArrayList<>(methods));
    }

    /**
     * 判断代码块是否使用了指定成员变量。
     *
     * 注意：此处为单文件 AST 启发式分析。
     * 对于无法通过语法结构确定的复杂作用域，建议结合 Symbol Solver。
     */
    private boolean isFieldUsed(Node node, String fieldName, TypeDeclaration<?> targetType) {
        final boolean[] used = {false};

        node.accept(new VoidVisitorAdapter<Void>() {

            @Override
            public void visit(NameExpr expr, Void arg) {
                super.visit(expr, arg);

                if (!fieldName.equals(expr.getNameAsString())) {
                    return;
                }

                // 排除局部变量、参数等同名变量。
                if (!isShadowed(expr, fieldName)) {
                    used[0] = true;
                }
            }

            @Override
            public void visit(FieldAccessExpr expr, Void arg) {
                super.visit(expr, arg);

                if (!fieldName.equals(expr.getNameAsString())) {
                    return;
                }

                // 只识别明确指向当前对象或外部 this 的字段访问。
                if (isThisReference(expr.getScope())) {
                    used[0] = true;
                }
            }

            @Override
            public void visit(AssignExpr expr, Void arg) {
                super.visit(expr, arg);

                // 赋值左侧也是字段使用。
                if (expr.getTarget() instanceof NameExpr) {
                    NameExpr nameExpr = (NameExpr) expr.getTarget();
                    if (fieldName.equals(nameExpr.getNameAsString())
                            && !isShadowed(nameExpr, fieldName)) {
                        used[0] = true;
                    }
                }
            }

            @Override
            public void visit(UnaryExpr expr, Void arg) {
                super.visit(expr, arg);

                // ++、-- 等操作。
                if (expr.getExpression() instanceof NameExpr) {
                    NameExpr nameExpr = (NameExpr) expr.getExpression();
                    if (fieldName.equals(nameExpr.getNameAsString())
                            && !isShadowed(nameExpr, fieldName)) {
                        used[0] = true;
                    }
                }
            }
        }, null);

        return used[0];
    }

    /**
     * 判断字段访问是否明确指向 this。
     */
    private boolean isThisReference(Node scope) {
        if (scope.toString().equals("this") || scope.toString().equals("super")) {
            return true;
        }
        // 支持 Outer.this.field。
        return scope.toString().endsWith(".this");
    }

    /**
     * 判断 NameExpr 是否被局部变量或参数遮蔽。
     */
    private boolean isShadowed(NameExpr expr, String name) {
        Node current = expr;

        while (current.getParentNode().isPresent()) {
            current = current.getParentNode().get();

            // 方法参数。
            if (current instanceof MethodDeclaration) {
                MethodDeclaration method = (MethodDeclaration) current;
                for (Parameter parameter : method.getParameters()) {
                    if (parameter.getNameAsString().equals(name)) {
                        return true;
                    }
                }
            }

            // 构造方法参数。
            if (current instanceof ConstructorDeclaration) {
                ConstructorDeclaration constructor = (ConstructorDeclaration) current;
                for (Parameter parameter : constructor.getParameters()) {
                    if (parameter.getNameAsString().equals(name)) {
                        return true;
                    }
                }
            }

            // Lambda 参数。
            if (current instanceof LambdaExpr) {
                LambdaExpr lambda = (LambdaExpr) current;
                for (Parameter parameter : lambda.getParameters()) {
                    if (parameter.getNameAsString().equals(name)) {
                        return true;
                    }
                }
            }

            // Catch 参数。
            if (current instanceof CatchClause) {
                CatchClause clause = (CatchClause) current;
                if (clause.getParameter().getNameAsString().equals(name)) {
                    return true;
                }
            }

            // 增强 for 循环变量。
            if (current instanceof ForEachStmt) {
                ForEachStmt stmt = (ForEachStmt) current;
                if (stmt.getVariable().getVariables().stream()
                        .anyMatch(v -> v.getNameAsString().equals(name))) {
                    return true;
                }
            }

            // 当前代码块中的局部变量声明。
            if (current instanceof BlockStmt) {
                BlockStmt block = (BlockStmt) current;
                for (VariableDeclarator variable : block.findAll(VariableDeclarator.class)) {
                    if (variable.getNameAsString().equals(name)
                            && variable.getParentNode().isPresent()
                            && variable.getParentNode().get().getParentNode().isPresent()) {
                        Node declaration = variable.getParentNode().get().getParentNode().get();
                        if (containsNode(declaration, expr)) {
                            return true;
                        }
                    }
                }
            }

            // 遇到方法边界停止。
            if (current instanceof MethodDeclaration
                    || current instanceof ConstructorDeclaration) {
                break;
            }
        }

        return false;
    }

    /**
     * 判断父节点是否包含目标节点。
     */
    private boolean containsNode(Node parent, Node child) {
        Node current = child;
        while (current.getParentNode().isPresent()) {
            current = current.getParentNode().get();
            if (current == parent) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取类全限定名，包含内部类层级。
     */
    private String getClassName(CompilationUnit cu, TypeDeclaration<?> type) {
        List<String> names = new ArrayList<>();
        Node current = type;

        while (current != null) {
            if (current instanceof TypeDeclaration) {
                names.add(((TypeDeclaration<?>) current).getNameAsString());
            }
            current = current.getParentNode().orElse(null);
        }

        Collections.reverse(names);

        String packageName = cu.getPackageDeclaration()
                .map(p -> p.getNameAsString()).orElse("");

        StringBuilder result = new StringBuilder(packageName);
        for (String name : names) {
            if (result.length() > 0) {
                result.append(".");
            }
            result.append(name);
        }
        return result.toString();
    }

    /**
     * 获取方法或代码块所属的类全限定名。
     */
    private String getEnclosingClassName(CompilationUnit cu, Node node) {
        Node current = node;
        while (current != null && !(current instanceof TypeDeclaration)) {
            current = current.getParentNode().orElse(null);
        }
        return current == null ? "" : getClassName(cu, (TypeDeclaration<?>) current);
    }

    private boolean containsLine(Node node, int line) {
        return node.getRange().map(range ->
                line >= range.begin.line && line <= range.end.line).orElse(false);
    }

    private int getRangeLength(Node node) {
        return node.getRange().map(range ->
                range.end.line - range.begin.line).orElse(Integer.MAX_VALUE);
    }

    /**
     * 分析结果。
     */
    public static class AnalysisResult {

        private String className;
        private String matchType;
        private String methodName;
        private String fieldName;
        private List<String> methods = new ArrayList<>();

        public static AnalysisResult empty() {
            return new AnalysisResult();
        }

        public static AnalysisResult method(String className, String methodName) {
            AnalysisResult result = new AnalysisResult();
            result.className = className;
            result.matchType = MATCH_METHOD;
            result.methodName = methodName;
            return result;
        }

        public static AnalysisResult initializer(String className, String methodName) {
            AnalysisResult result = new AnalysisResult();
            result.className = className;
            result.matchType = MATCH_INITIALIZER;
            result.methodName = methodName;
            return result;
        }

        public static AnalysisResult field(String className, String fieldName,
                                           List<String> methods) {
            AnalysisResult result = new AnalysisResult();
            result.className = className;
            result.matchType = MATCH_FIELD;
            result.fieldName = fieldName;
            result.methods = methods;
            return result;
        }

        public String getClassName() {
            return className;
        }

        public String getMatchType() {
            return matchType;
        }

        public String getMethodName() {
            return methodName;
        }

        public String getFieldName() {
            return fieldName;
        }

        public List<String> getMethods() {
            return methods;
        }

        @Override
        public String toString() {
            return "AnalysisResult{" +
                    "className='" + className + '\'' +
                    ", matchType='" + matchType + '\'' +
                    ", methodName='" + methodName + '\'' +
                    ", fieldName='" + fieldName + '\'' +
                    ", methods=" + methods +
                    '}';
        }
    }

    public static void main(String[] args) throws IOException {
        JavaCodeAnalyzer analyzer = new JavaCodeAnalyzer();
        AnalysisResult analyze = analyzer.analyze("D:\\ProjectCode\\workspace\\thomas\\zblog\\zblog-services\\zblog-business\\zblog-content\\src\\main\\java\\com\\github\\stazxr\\zblog\\content\\service\\impl\\ArticleServiceImpl.java", 116);
        System.out.println(analyze);
    }
}