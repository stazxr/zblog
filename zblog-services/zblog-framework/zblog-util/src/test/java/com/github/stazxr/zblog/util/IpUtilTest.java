package com.github.stazxr.zblog.util;

import com.github.stazxr.zblog.util.net.IpUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IpUtilTest {
    @Test
    void ipv4RoundTripIncludesUnsignedAddresses() {
        for (String address : new String[]{"0.0.0.0", "127.0.0.1", "192.123.27.2", "255.255.255.255"}) {
            assertEquals(address, IpUtils.parseNumToIp(IpUtils.formatIpToNum(address)));
        }
    }
}
