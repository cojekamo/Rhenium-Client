/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.gui;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class SpectreMascotFocus {
    private final LinkedHashSet<String> active = new LinkedHashSet();
    private final Set<String> seen = new HashSet<String>();
    private final LinkedHashSet<String> tasks = new LinkedHashSet();
    private boolean initialized;
    private String action;
    private long actionUntil;

    SpectreMascotFocus() {
    }

    public void toggled(String id, boolean enabled, boolean startupDefault) {
        this.active.remove(id);
        if (enabled && (this.initialized || !startupDefault)) {
            this.active.add(id);
            this.actionUntil = 0L;
        }
    }

    public void action(String id, long now) {
        this.action = id;
        this.actionUntil = now + 5000L;
    }

    public String update(Collection<String> enabled, Collection<String> startupEligible, long now) {
        return this.update(enabled, startupEligible, List.of(), now);
    }

    public String update(Collection<String> enabled, Collection<String> startupEligible, Collection<String> working, long now) {
        Iterator iterator;
        String chosen;
        for (String id2 : enabled) {
            if (this.seen.contains(id2) || !this.initialized && !startupEligible.contains(id2)) continue;
            this.active.add(id2);
        }
        this.active.removeIf(id -> !enabled.contains(id));
        this.seen.clear();
        this.seen.addAll(enabled);
        this.initialized = true;
        this.tasks.removeIf(id -> !working.contains(id));
        this.tasks.addAll(working);
        if (!this.tasks.isEmpty()) {
            chosen = "idle";
            iterator = this.tasks.iterator();
            while (iterator.hasNext()) {
                String id3;
                chosen = id3 = (String)iterator.next();
            }
            return chosen;
        }
        if (this.action != null && now < this.actionUntil) {
            return this.action;
        }
        chosen = "idle";
        iterator = this.active.iterator();
        while (iterator.hasNext()) {
            String id4;
            chosen = id4 = (String)iterator.next();
        }
        return chosen;
    }
}

