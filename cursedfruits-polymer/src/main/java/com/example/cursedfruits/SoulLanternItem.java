package com.example.cursedfruits;

import eu.pb4.polymer.core.api.item.SimplePolymerItem;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.core.GlobalPos;

/**
 * Фонарь душ: обычный предмет (не блок), выглядит на клиенте как стрела с кастомной моделью.
 * ПКМ -> телепорт на точку последней смерти игрока.
 */
public class SoulLanternItem extends SimplePolymerItem {
    /** true = фонарь тратится после использования */
    private static final boolean CONSUME_ON_USE = false;

    public SoulLanternItem(Item.Properties settings) {
        super(settings, Items.ARROW, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }

        GlobalPos death = DeathPoint.get(sp);
        if (death == null) {
            sp.sendSystemMessage(Component.literal("Точка смерти ещё не сохранена"), true);
            return InteractionResult.FAIL;
        }

        ServerLevel target = sp.level().getServer().getLevel(death.dimension());
        if (target == null) {
            return InteractionResult.FAIL;
        }

        sp.teleportTo(target,
                death.pos().getX() + 0.5, death.pos().getY(), death.pos().getZ() + 0.5,
                Set.of(), sp.getYRot(), sp.getXRot(), true);

        if (CONSUME_ON_USE) {
            player.getItemInHand(hand).shrink(1);
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
