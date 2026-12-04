package com.undercontroll.architecture;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.JavacTask;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SourceLayoutTest {

    @Test
    void eachNamedTypeHasItsOwnSourceFile() throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        List<String> violations = new ArrayList<>();
        try (var paths = Files.walk(Path.of("src"));
             var files = compiler.getStandardFileManager(null, null, null)) {
            var sources = paths.filter(p -> p.startsWith("src/main/java") || p.startsWith("src/test/java"))
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !List.of("package-info.java", "module-info.java").contains(p.getFileName().toString()))
                    .toList();
            var task = (JavacTask) compiler.getTask(null, files, null, List.of("-proc:none"), null,
                    files.getJavaFileObjectsFromPaths(sources));
            for (CompilationUnitTree unit : task.parse()) {
                var path = Path.of(unit.getSourceFile().toUri());
                var top = unit.getTypeDecls().stream().filter(ClassTree.class::isInstance).toList();
                if (top.size() != 1 || !path.getFileName().toString()
                        .equals(((ClassTree) top.getFirst()).getSimpleName() + ".java")) {
                    violations.add(path.toString());
                }
                new NamedTypeScanner(path, violations).scan(unit, 0);
            }
        }
        assertEquals(List.of(), violations);
    }
}
