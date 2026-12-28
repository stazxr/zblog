-- KEYS[1] 为缓存键，ARGV[1] 为有符号长整数的十进制字符串，ARGV[2] 为有效期（毫秒）。
-- 先比较符号，再比较长度和字典序，负数反向排序，避免 Lua 浮点数丢失精度。
local raw = redis.call('GET', KEYS[1])
local value = ARGV[1]
if raw then
    local old = cjson.decode(raw)
    local negative = string.sub(old, 1, 1) == '-'
    if negative ~= (string.sub(value, 1, 1) == '-') then
        if not negative then
            return old
        end
    elseif #old ~= #value then
        if (#old > #value) ~= negative then
            return old
        end
    elseif old == value or (old > value) ~= negative then
        return old
    end
end

-- 只有写入新值时才更新有效期。缓存使用 JSON 字符串，返回原始十进制字符串。
redis.call('PSETEX', KEYS[1], ARGV[2], cjson.encode(value))
return value
