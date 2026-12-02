/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_5250
 */
package dev.donut.client.namehider;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_5250;

@Environment(value=EnvType.CLIENT)
public final class SidebarTextSanitizer {
    private static final String REPLACEMENT = "";

    private SidebarTextSanitizer() {
    }

    public static class_2561 replaceUsername(class_2561 text, String username) {
        if (username == null || username.isEmpty()) {
            return text;
        }
        List<StyledSegment> segments = SidebarTextSanitizer.flatten(text);
        StringBuilder plain = new StringBuilder();
        for (StyledSegment segment : segments) {
            plain.append(segment.text());
        }
        List<Match> matches = SidebarTextSanitizer.findMatches(plain, username);
        if (matches.isEmpty()) {
            return text;
        }
        class_5250 result = class_2561.method_43473();
        int cursor = 0;
        for (Match match : matches) {
            SidebarTextSanitizer.appendRange(result, segments, cursor, match.start());
            result.method_10852((class_2561)class_2561.method_43470((String)REPLACEMENT).method_10862(SidebarTextSanitizer.styleAt(segments, match.start())));
            cursor = match.end();
        }
        SidebarTextSanitizer.appendRange(result, segments, cursor, plain.length());
        return result;
    }

    private static List<StyledSegment> flatten(class_2561 text) {
        ArrayList<StyledSegment> segments = new ArrayList<StyledSegment>();
        int offset = 0;
        for (class_2561 part : text.method_44746()) {
            String value = part.getString();
            if (value.isEmpty()) continue;
            segments.add(new StyledSegment(offset, value, part.method_10866()));
            offset += value.length();
        }
        return segments;
    }

    private static List<Match> findMatches(CharSequence text, String username) {
        ArrayList<Match> matches = new ArrayList<Match>();
        int length = username.length();
        int start = 0;
        while (start <= text.length() - length) {
            boolean rightBoundary;
            int end = start + length;
            boolean leftBoundary = start == 0 || !SidebarTextSanitizer.isUsernameCharacter(text.charAt(start - 1));
            boolean bl = rightBoundary = end == text.length() || !SidebarTextSanitizer.isUsernameCharacter(text.charAt(end));
            if (leftBoundary && rightBoundary && SidebarTextSanitizer.regionMatchesIgnoreCase(text, start, username)) {
                matches.add(new Match(start, end));
                start = end;
                continue;
            }
            ++start;
        }
        return matches;
    }

    private static boolean regionMatchesIgnoreCase(CharSequence text, int start, String username) {
        for (int i = 0; i < username.length(); ++i) {
            char expected;
            char actual = text.charAt(start + i);
            if (actual == (expected = username.charAt(i)) || Character.toLowerCase(actual) == Character.toLowerCase(expected)) continue;
            return false;
        }
        return true;
    }

    private static boolean isUsernameCharacter(char value) {
        return value == '_' || value >= '0' && value <= '9' || value >= 'A' && value <= 'Z' || value >= 'a' && value <= 'z';
    }

    private static class_2583 styleAt(List<StyledSegment> segments, int index) {
        for (StyledSegment segment : segments) {
            if (index < segment.start() || index >= segment.end()) continue;
            return segment.style();
        }
        return class_2583.field_24360;
    }

    private static void appendRange(class_5250 output, List<StyledSegment> segments, int start, int end) {
        if (start >= end) {
            return;
        }
        for (StyledSegment segment : segments) {
            if (segment.end() <= start) continue;
            if (segment.start() >= end) break;
            int from = Math.max(start, segment.start()) - segment.start();
            int to = Math.min(end, segment.end()) - segment.start();
            output.method_10852((class_2561)class_2561.method_43470((String)segment.text().substring(from, to)).method_10862(segment.style()));
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record StyledSegment(int start, String text, class_2583 style) {
        int end() {
            return this.start + this.text.length();
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Match(int start, int end) {
    }
}

