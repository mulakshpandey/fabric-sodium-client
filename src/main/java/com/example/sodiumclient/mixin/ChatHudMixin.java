package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow @Final private List<ChatHudLine> messages;
    @Shadow @Final private List<ChatHudLine.Visible> visibleMessages;

    @Unique
    private static final DateTimeFormatter AETHERIS_TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    @Unique
    private String aetheris$lastRawMessage = "";
    @Unique
    private int aetheris$repeatCount = 1;
    @Unique
    private long aetheris$lastAutoGgMs = 0L;

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"), cancellable = true)
    private void aetheris$filterBlankSpam(Text message, MessageSignatureData signature,
                                          MessageIndicator indicator, CallbackInfo ci) {
        if (message == null) return;
        String raw = message.getString();
        if (SodiumClientMod.CONFIG.isEnabled("anti_spam") && raw.trim().isEmpty()) {
            ci.cancel();
            return;
        }
        // AutoGG match-end detection (with 20s cooldown to avoid spam)
        if (SodiumClientMod.CONFIG.isEnabled("auto_gg") && this.client.player != null && this.client.getNetworkHandler() != null) {
            String lower = raw.toLowerCase(Locale.ROOT);
            long now = System.currentTimeMillis();
            if (now - aetheris$lastAutoGgMs > 20_000L
                    && (lower.contains("victory!") || lower.contains("game over!")
                    || lower.contains("1st killer") || lower.contains("won the game"))) {
                aetheris$lastAutoGgMs = now;
                this.client.getNetworkHandler().sendChatMessage("gg");
            }
        }
    }

    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
            at = @At("HEAD"), argsOnly = true)
    private Text aetheris$enhanceChatMessage(Text original) {
        if (original == null) return null;
        String raw = original.getString();
        Text result = original;

        if (SodiumClientMod.CONFIG.isEnabled("compact_chat")) {
            if (!raw.isBlank() && raw.equals(aetheris$lastRawMessage) && !this.messages.isEmpty()) {
                aetheris$repeatCount++;
                this.messages.remove(0);
                // Remove corresponding wrapped visible lines for that previous message
                if (!this.visibleMessages.isEmpty()) {
                    this.visibleMessages.remove(0);
                    while (!this.visibleMessages.isEmpty() && !this.visibleMessages.get(0).endOfEntry()) {
                        this.visibleMessages.remove(0);
                    }
                }
                result = result.copy().append(Text.literal(" §8[§bx" + aetheris$repeatCount + "§8]"));
            } else {
                aetheris$lastRawMessage = raw;
                aetheris$repeatCount = 1;
            }
        }

        if (SodiumClientMod.CONFIG.isEnabled("chat_timestamps")) {
            String stamp = LocalTime.now().format(AETHERIS_TIME_FMT);
            result = Text.literal("§8[" + stamp + "] §r").append(result);
        }
        return result;
    }

    @ModifyConstant(method = {"addMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V", "addVisibleMessage"},
            constant = @Constant(intValue = 100), require = 0)
    private int aetheris$expandChatHistory(int original) {
        return SodiumClientMod.CONFIG.isEnabled("chat_5000") ? 5000 : original;
    }
}
