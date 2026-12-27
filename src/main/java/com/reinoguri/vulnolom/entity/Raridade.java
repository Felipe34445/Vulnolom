package com.reinoguri.vulnolom.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;

/** Mantem as criaturas raras no mundo: um sorteio e no maximo uma por regiao. */
final class Raridade {
    static boolean permite(Class<? extends Entity> tipo, ServerLevelAccessor level, MobSpawnType motivo,
            BlockPos pos, RandomSource random, int chance, int raio) {
        if (motivo != MobSpawnType.NATURAL && motivo != MobSpawnType.CHUNK_GENERATION) {
            return true;
        }
        return random.nextInt(chance) == 0
                && level.getEntitiesOfClass(tipo, new AABB(pos).inflate(raio, 32.0, raio)).isEmpty();
    }

    private Raridade() {
    }
}
