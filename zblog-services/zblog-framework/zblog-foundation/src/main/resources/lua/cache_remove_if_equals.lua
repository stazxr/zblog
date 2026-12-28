-- 仅当 KEYS[1] 的值与 ARGV[1] 一致时删除，返回删除的键数。
if redis.call('GET', KEYS[1]) == ARGV[1] then
    return redis.call('DEL', KEYS[1])
end
return 0
