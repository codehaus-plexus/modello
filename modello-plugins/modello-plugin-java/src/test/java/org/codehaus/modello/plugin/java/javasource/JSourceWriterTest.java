package org.codehaus.modello.plugin.java.javasource;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.io.Writer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JSourceWriterTest {

    private static final IOException FAILURE = new IOException("disk full");

    private static final class FailingWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw FAILURE;
        }

        @Override
        public void flush() throws IOException {
            throw FAILURE;
        }

        @Override
        public void close() throws IOException {
            throw FAILURE;
        }
    }

    @Test
    void writesIndentedLines() {
        StringWriter out = new StringWriter();
        JSourceWriter writer = new JSourceWriter(out);
        writer.setLineSeparator("\n");
        writer.writeln("a {");
        writer.indent();
        writer.writeln("b;");
        writer.unindent();
        writer.writeln("}");
        writer.flush();

        assertEquals("a {\n    b;\n}\n", out.toString());
    }

    @Test
    void reportsWriteFailure() {
        JSourceWriter writer = new JSourceWriter(new FailingWriter());

        UncheckedIOException e = assertThrows(UncheckedIOException.class, () -> writer.writeln("x"));
        assertSame(FAILURE, e.getCause());
        assertThrows(UncheckedIOException.class, () -> writer.write("x"));
    }

    @Test
    void reportsFlushAndCloseFailure() {
        JSourceWriter writer = new JSourceWriter(new FailingWriter());

        assertThrows(UncheckedIOException.class, writer::flush);
        assertThrows(UncheckedIOException.class, writer::close);
    }
}
