package com.undercontroll.architecture;

import com.sun.source.tree.ClassTree;
import com.sun.source.util.TreeScanner;
import java.nio.file.Path;
import java.util.List;

final class NamedTypeScanner extends TreeScanner<Void, Integer> {

    private final Path path;
    private final List<String> violations;

    NamedTypeScanner(Path path, List<String> violations) {
        this.path = path;
        this.violations = violations;
    }

    @Override
    public Void visitClass(ClassTree type, Integer depth) {
        if (depth > 0 && !type.getSimpleName().isEmpty()) {
            violations.add(path + " -> " + type.getSimpleName());
        }
        return super.visitClass(type, depth + 1);
    }
}
