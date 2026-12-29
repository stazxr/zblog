-- 仅当旧值匹配且尚未过期时原子替换，保留原到期时间。
if redis.call('GET', KEYS[1]) ~= ARGV[1] then
    return 0
end
local ttl = redis.call('PTTL', KEYS[1])
if ttl <= 0 then
    return 0
end
redis.call('SET', KEYS[1], ARGV[2], 'PX', ttl)
return 1
