export const auditGroup = {
    title: '审计信息', collapsed: true, maxColumns: 2,
    fields: [
        {key: 'id', label: '编号', full: true, copyable: true},
        {key: 'createUsername', label: '创建用户'},
        {key: 'createTime', label: '创建时间'},
        {key: 'updateUsername', label: '更新用户'},
        {key: 'updateTime', label: '更新时间'}
    ]
}
