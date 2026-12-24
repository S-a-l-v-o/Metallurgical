package com.salvo.metallurgical.common.registry;

import com.salvo.metallurgical.client.screen.BrickFurnaceMenu;
import com.salvo.metallurgical.client.screen.BrickFurnaceScreen;
import com.tterrag.registrate.util.entry.MenuEntry;

import static com.salvo.metallurgical.Metallurgical.REGISTRATE;

public class MetallurgicalMenuTypes
{
    public static final MenuEntry<BrickFurnaceMenu> BRICK_FURNACE_MENU = REGISTRATE
            .menu("brick_furnace_menu", BrickFurnaceMenu::new, () -> BrickFurnaceScreen::new)
            .register();

    public static void register() {}
}
