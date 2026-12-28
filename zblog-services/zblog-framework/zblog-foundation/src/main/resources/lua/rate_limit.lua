-- 当前时间（毫秒）
local now = tonumber(ARGV[1])

-- 时间窗口（毫秒）
local window = tonumber(ARGV[2])

-- 最大请求次数
local maxCount = tonumber(ARGV[3])

-- 请求唯一标识
local member = ARGV[4]

-- 所有维度共用一个滑动窗口，拒绝时不消耗其他维度的额度。
for _, key in ipairs(KEYS) do
    redis.call("ZREMRANGEBYSCORE", key, 0, now - window)
    if redis.call("ZCARD", key) >= maxCount then
        return 0
    end
end

for _, key in ipairs(KEYS) do
    redis.call("ZADD", key, now, member)
    redis.call("PEXPIRE", key, window)
end
return 1
