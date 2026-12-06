package garden.inbloom.fear_of_dark.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Player.class)
abstract public class PlayerMixin {

    @Unique
    private final Player player = (Player) (Object) this;

    @WrapMethod(method = "tick")
    public void tick(Operation<Void> original) {
        Level level = player.level();
        if (player.tickCount % 10 == 0) {
            if (!player.hasEffect(MobEffects.NIGHT_VISION) && !level.isClientSide() &&
                    !player.isCreative() && !player.isSpectator()) {
                int skyLight = level.getBrightness(LightLayer.SKY, player.blockPosition()) - level.getSkyDarken();
                int blockLight = level.getBrightness(LightLayer.BLOCK, player.blockPosition());

                int realLight = Math.max(skyLight, blockLight);

                if (realLight <= 4) {
                    int amp = realLight == 0 ? 1 : 0;
                    player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, amp, true, false));
                    player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 30, amp, true, false));
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, amp, true, false));
                }
            }
        }

        original.call();
    }
}
