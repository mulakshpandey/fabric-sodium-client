package com.example.sodiumclient.module;

import net.minecraft.client.option.KeyBinding;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * Defines a real, implemented Aetheris module card and its verified control callbacks.
 */
public final class ModuleDef {
    public record SliderSpec(
            String label,
            double min,
            double max,
            double step,
            DoubleSupplier getter,
            DoubleConsumer setter,
            DoubleFunction<String> formatter
    ) {}

    public record DropdownSpec(
            String label,
            String[] options,
            Supplier<String> getter,
            Consumer<String> setter
    ) {}

    public record ActionSpec(
            String label,
            Runnable callback
    ) {}

    public final ModuleCategory category;
    public final String key;
    public final String name;
    public final String description;
    public final boolean hasToggle;
    public final BooleanSupplier toggleGetter;
    public final Consumer<Boolean> toggleSetter;
    public final SliderSpec slider;
    public final DropdownSpec dropdown;
    public final KeyBinding keybind;
    public final String keybindLabel;
    public final ActionSpec action;

    public ModuleDef(ModuleCategory category, String key, String name, String description,
                     boolean hasToggle, BooleanSupplier toggleGetter, Consumer<Boolean> toggleSetter,
                     SliderSpec slider, DropdownSpec dropdown,
                     KeyBinding keybind, String keybindLabel, ActionSpec action) {
        this.category = category;
        this.key = key;
        this.name = name;
        this.description = description;
        this.hasToggle = hasToggle;
        this.toggleGetter = toggleGetter;
        this.toggleSetter = toggleSetter;
        this.slider = slider;
        this.dropdown = dropdown;
        this.keybind = keybind;
        this.keybindLabel = keybindLabel;
        this.action = action;
    }

    public int desiredHeight() {
        int h = 38;
        if (slider != null) h += 24;
        if (dropdown != null) h += 22;
        if (keybind != null) h += 22;
        if (action != null) h += 22;
        return h;
    }
}
