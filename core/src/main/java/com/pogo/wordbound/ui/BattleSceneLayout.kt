package com.pogo.wordbound.ui

/** Explicit geometry for the 480 × 854 portrait battle composition. */
internal object BattleSceneLayout {
    // Top HUD cluster matching the reference composition
    const val HEADER_PANEL_X = 180f
    const val HEADER_PANEL_Y = 796f
    const val HEADER_PANEL_WIDTH = 120f
    const val HEADER_PANEL_HEIGHT = 48f

    const val WAVE_PILL_X = 192f
    const val WAVE_PILL_Y = 754f
    const val WAVE_PILL_WIDTH = 96f
    const val WAVE_PILL_HEIGHT = 42f

    const val HERO_PORTRAIT_X = 8f
    const val HERO_PORTRAIT_Y = 780f
    const val HERO_PORTRAIT_SIZE = 62f

    const val HERO_NAMEPLATE_X = 62f
    const val HERO_NAMEPLATE_Y = 805f
    const val HERO_NAMEPLATE_WIDTH = 114f
    const val HERO_NAMEPLATE_HEIGHT = 33f

    const val HERO_HP_X = 64f
    const val HERO_HP_Y = 782f
    const val HERO_HP_WIDTH = 112f
    const val HERO_HP_HEIGHT = 21f

    const val ENEMY_PORTRAIT_X = 410f
    const val ENEMY_PORTRAIT_Y = 780f
    const val ENEMY_PORTRAIT_SIZE = 62f

    const val ENEMY_NAMEPLATE_X = 304f
    const val ENEMY_NAMEPLATE_Y = HERO_NAMEPLATE_Y
    const val ENEMY_NAMEPLATE_WIDTH = 114f
    const val ENEMY_NAMEPLATE_HEIGHT = HERO_NAMEPLATE_HEIGHT

    const val ENEMY_HP_X = 304f
    const val ENEMY_HP_Y = HERO_HP_Y
    const val ENEMY_HP_WIDTH = 112f
    const val ENEMY_HP_HEIGHT = HERO_HP_HEIGHT

    // Left stone margin pause/menu circular button
    const val PAUSE_X = 11f
    const val PAUSE_Y = 456f
    const val PAUSE_SIZE = 48f

    // Ornate wooden word tray bar sitting on the stone terrace lip
    const val WORD_TRAY_PANEL_X = 46f
    const val WORD_TRAY_PANEL_Y = 524f
    const val WORD_TRAY_PANEL_WIDTH = 388f
    const val WORD_TRAY_PANEL_HEIGHT = 48f

    // Ornate gilded wood 4x5 board centered over the recessed ruin arch
    const val BOARD_PANEL_X = 68f
    const val BOARD_PANEL_Y = 144f
    const val BOARD_PANEL_WIDTH = 344f
    const val BOARD_PANEL_HEIGHT = 376f

    // Glowing word/status strip directly below the board above ATTACK
    const val STATUS_PANEL_X = 42f
    const val STATUS_PANEL_Y = 94f
    const val STATUS_PANEL_WIDTH = 396f
    const val STATUS_PANEL_HEIGHT = 44f

    // Bottom action bar: CLEAR (left), ATTACK (center), WORDS counter (right)
    const val FOOTER_PANEL_X = 12f
    const val FOOTER_PANEL_Y = 12f
    const val FOOTER_PANEL_WIDTH = 456f
    const val FOOTER_PANEL_HEIGHT = 78f

    const val ACTION_BAR_X = 12f
    const val ACTION_BAR_Y = 12f
    const val ACTION_BAR_WIDTH = 456f
    const val ACTION_BAR_HEIGHT = 78f

    const val CLEAR_X = 4f
    const val CLEAR_Y = 8f
    const val CLEAR_WIDTH = 86f
    const val CLEAR_HEIGHT = 62f

    const val ATTACK_X = 96f
    const val ATTACK_Y = 2f
    const val ATTACK_WIDTH = 264f
    const val ATTACK_HEIGHT = 74f

    const val WORDS_PANEL_X = 378f
    const val WORDS_PANEL_Y = 20f
    const val WORDS_PANEL_WIDTH = 86f
    const val WORDS_PANEL_HEIGHT = 62f

    const val LOWER_ROW_Y = 0f
    const val LOWER_ROW_HEIGHT = 48f
    const val MENU_X = 132f
    const val MENU_WIDTH = 168f
}
