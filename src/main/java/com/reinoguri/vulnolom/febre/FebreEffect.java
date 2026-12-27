package com.reinoguri.vulnolom.febre;

import com.reinoguri.vulnolom.Vulnolom;
import java.util.Set;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.EffectCure;

/** Parte visivel da doenca (a incubacao e silenciosa e nao usa efeito). */
public class FebreEffect extends MobEffect {
    public FebreEffect() {
        super(MobEffectCategory.HARMFUL, 0xD9D4C3);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, Vulnolom.id("febre_passo"), -0.12D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.ATTACK_DAMAGE, Vulnolom.id("febre_golpe"), -0.15D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.BLOCK_BREAK_SPEED, Vulnolom.id("febre_trabalho"), -0.2D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance effectInstance) {
        // Leite nao cura uma peste.
    }
}
