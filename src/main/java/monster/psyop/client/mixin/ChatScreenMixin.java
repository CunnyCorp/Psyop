package monster.psyop.client.mixin;

import monster.psyop.client.command.CommandManager;
import monster.psyop.client.command.CommandSuggestions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin to intercept chat messages for command processing and render visual feedback.
 */
@Mixin(value = ChatScreen.class, priority = 777)
public class ChatScreenMixin {
    
    @Shadow
    protected EditBox input;
    
    @Unique
    private CommandSuggestions psyop$suggestions;
    
    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        psyop$suggestions = new CommandSuggestions((ChatScreen)(Object)this, input);
    }
    
    /**
     * Intercepts key presses to handle commands before they are sent.
     */
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        String message = input.getValue();
        boolean isCommandMode = message != null && message.startsWith(CommandManager.PREFIX);
        
        // Tab, Up, Down keys for autocomplete when in command mode
        if (isCommandMode && psyop$suggestions != null) {
            // Tab = 258, Up = 265, Down = 264
            if (keyCode == 258 || keyCode == 265 || keyCode == 264) {
                if (psyop$suggestions.keyPressed(keyCode)) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
        
        // Enter key = 257
        if (keyCode == 257) {
            String trimmedMessage = message != null ? message.trim() : "";
            if (CommandManager.get().handleChat(trimmedMessage)) {
                // Add to chat history so user can recall with up arrow
                Minecraft mc = Minecraft.getInstance();
                ChatComponent chat = mc.gui.getChat();
                chat.addRecentChat(trimmedMessage);
                
                // Command was handled, close the chat screen
                input.setValue("");
                mc.setScreen(null);
                cir.setReturnValue(true);
            }
        }
    }
    
    @Inject(method = "onEdited", at = @At("TAIL"))
    private void onEdited(String text, CallbackInfo ci) {
        if (psyop$suggestions != null) {
            psyop$suggestions.updateSuggestions(text);
        }
    }
    
    @Inject(method = "render", at = @At("TAIL"))
    private void onRender(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (psyop$suggestions != null) {
            psyop$suggestions.render(graphics, mouseX, mouseY);
        }
    }
    
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onMouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (psyop$suggestions != null && psyop$suggestions.mouseClicked((int) mouseX, (int) mouseY, button)) {
            cir.setReturnValue(true);
        }
    }
    
    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void onMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (psyop$suggestions != null && psyop$suggestions.mouseScrolled(scrollY)) {
            cir.setReturnValue(true);
        }
    }
}
