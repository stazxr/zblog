package com.github.stazxr.zblog.foundation.encryption.util;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 验证摘要编码、输出格式和流的所有权。 */
class Md5UtilsTest {
    @Test
    void textUsesUtf8AndLowercaseHex() {
        String text = "小隅🐈";
        assertEquals("9d4a827d6f6ba867a6496ab9a5634640", Md5Utils.md5(text));
        assertEquals(Md5Utils.md5(text.getBytes(StandardCharsets.UTF_8)), Md5Utils.md5(text));
        assertEquals("900150983cd24fb0d6963f7d28e17f72", Md5Utils.md5("abc"));
        assertEquals("0cc175b9c0f1b6a831c399e269772661", Md5Utils.md5("a"));
    }

    @Test
    void emptyInputsHaveTheSameDigest() {
        String empty = "d41d8cd98f00b204e9800998ecf8427e";
        assertEquals(empty, Md5Utils.md5(""));
        assertEquals(empty, Md5Utils.md5(new byte[0]));
        assertEquals(empty, Md5Utils.md5(new ByteArrayInputStream(new byte[0])));
    }

    @Test
    void readsMultipleChunksWithoutClosingStream() {
        byte[] bytes = new byte[8192 * 3 + 17];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }
        ByteArrayInputStream stream = new ByteArrayInputStream(bytes) {
            @Override
            public void close() {
                fail("摘要工具不应关闭调用方的输入流");
            }
        };
        assertEquals(Md5Utils.md5(bytes), Md5Utils.md5(stream));
        assertEquals(0, stream.available());
    }

    @Test
    void readFailureKeepsCauseAndDoesNotCloseStream() throws IOException {
        InputStream stream = mock(InputStream.class);
        IOException failure = new IOException("read failed");
        when(stream.read(any(byte[].class))).thenThrow(failure);
        UncheckedIOException error = assertThrows(UncheckedIOException.class, () -> Md5Utils.md5(stream));
        assertSame(failure, error.getCause());
        verify(stream, never()).close();
    }

    @Test
    void copiesOnlyRemainingBytesAndLeavesBothStreamsOpen() throws IOException {
        byte[] bytes = new byte[16389];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }
        InputStream input = spy(new ByteArrayInputStream(bytes));
        assertEquals(0, input.read());
        ByteArrayOutputStream output = spy(new ByteArrayOutputStream());
        byte[] expected = java.util.Arrays.copyOfRange(bytes, 1, bytes.length);
        assertEquals(Md5Utils.md5(expected), Md5Utils.copyAndDigest(input, output));
        assertArrayEquals(expected, output.toByteArray());
        verify(output).flush();
        verify(input, never()).close();
        verify(output, never()).close();
    }

    @Test
    void writeFailureRetainsCauseAndLeavesStreamsOpen() throws IOException {
        InputStream input = spy(new ByteArrayInputStream(new byte[]{42}));
        OutputStream output = mock(OutputStream.class);
        IOException failure = new IOException("write failed");
        doThrow(failure).when(output).write(any(byte[].class), anyInt(), anyInt());
        UncheckedIOException error = assertThrows(UncheckedIOException.class,
                () -> Md5Utils.copyAndDigest(input, output));
        assertSame(failure, error.getCause());
        verify(input, never()).close();
        verify(output, never()).close();
    }
}
