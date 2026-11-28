package dev.frigidus.temperature.insulation;

import net.minecraft.nbt.AbstractNbtList;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NbtPathResolver {

    private static final Pattern SEGMENT_PATTERN =
            Pattern.compile(
                    "^([^\\.\\[\\]]+)((?:\\[(?:\\*|[0-9]+)\\])*)$"
            );

    private static final Pattern INDEX_PATTERN =
            Pattern.compile("\\[(\\*|[0-9]+)\\]");

    private NbtPathResolver() {
    }

    public static List<NbtElement> resolve(
            NbtCompound root,
            String path
    ) {
        if (root == null
                || path == null
                || path.isBlank()) {
            return List.of();
        }

        List<NbtElement> current = List.of(root);

        String[] segments = path.split("\\.", -1);

        for (String segment : segments) {
            Matcher matcher =
                    SEGMENT_PATTERN.matcher(segment);

            if (!matcher.matches()) {
                return List.of();
            }

            current = resolveKey(
                    current,
                    matcher.group(1)
            );

            if (current.isEmpty()) {
                return List.of();
            }

            Matcher indexMatcher =
                    INDEX_PATTERN.matcher(
                            matcher.group(2)
                    );

            while (indexMatcher.find()) {
                current = resolveIndex(
                        current,
                        indexMatcher.group(1)
                );

                if (current.isEmpty()) {
                    return List.of();
                }
            }
        }

        return List.copyOf(current);
    }

    private static List<NbtElement> resolveKey(
            List<NbtElement> elements,
            String key
    ) {
        List<NbtElement> result = new ArrayList<>();

        for (NbtElement element : elements) {
            if (!(element instanceof NbtCompound compound)) {
                continue;
            }

            NbtElement value = compound.get(key);

            if (value != null) {
                result.add(value);
            }
        }

        return result;
    }

    private static List<NbtElement> resolveIndex(
            List<NbtElement> elements,
            String index
    ) {
        List<NbtElement> result = new ArrayList<>();

        boolean wildcard = index.equals("*");

        int numericIndex = -1;

        if (!wildcard) {
            try {
                numericIndex = Integer.parseInt(index);
            } catch (NumberFormatException exception) {
                return List.of();
            }
        }

        for (NbtElement element : elements) {
            if (!(element instanceof AbstractNbtList<?> list)) {
                continue;
            }

            if (wildcard) {
                for (int i = 0; i < list.size(); i++) {
                    result.add(list.get(i));
                }
            } else if (numericIndex >= 0
                    && numericIndex < list.size()) {
                result.add(list.get(numericIndex));
            }
        }

        return result;
    }

    public static List<String> resolveStrings(
            NbtCompound root,
            String path
    ) {
        List<String> values = new ArrayList<>();

        for (NbtElement element : resolve(root, path)) {
            values.add(element.asString());
        }

        return List.copyOf(values);
    }
}
