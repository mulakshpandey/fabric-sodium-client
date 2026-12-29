package com.example.sodiumclient.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor {
    @Accessor("value")
    Object aetheris$getRawValue();

    @Accessor("value")
    void aetheris$setRawValue(Object value);
}
