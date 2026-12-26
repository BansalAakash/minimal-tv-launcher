package com.roomremote.launcher;

/** The colours of each season, for the light and the dim theme. Autumn is the room's original beige. */
final class Look {
    static final int WINTER = 0, SPRING = 1, SUMMER = 2, MONSOON = 3, AUTUMN = 4;

    // which colour
    static final int BASE = 0, CORNER = 1, SKY = 2, FACE = 3, LIT = 4, BORDER = 5, MUTED = 6, SCRIM = 7, HILL = 8, HILL2 = 9, FLOOR = 10, FLOOR2 = 11;
    private static final int[][] LIGHT = {
        {0xFF6D8094, 0xFF2F3F54, 0xFFDCE9F5, 0xF2B3C1CE, 0xFFC9D5DF, 0xFF6C7D8E, 0xFF2B3744, 0xF28496A8, 0xFFB4C4D3, 0xFF93A6B8, 0xFFDCE6EF, 0xFFAFC0D0},
        {0xFF7F9374, 0xFF3F5240, 0xFFF0F2D2, 0xF2C3CDAE, 0xFFD3DCC0, 0xFF75855F, 0xFF36452F, 0xF291A283, 0xFF6F8F5C, 0xFF55754A, 0xFF86A86A, 0xFF5F8350},
        {0xFFA07A48, 0xFF5E3C1E, 0xFFFFDFA0, 0xF2D6B27A, 0xFFE3C593, 0xFF94692F, 0xFF55391A, 0xF2B58D57, 0xFFCB9A5B, 0xFFAD7C42, 0xFFE2BA7C, 0xFFC29556},
        {0xFF5F7D7C, 0xFF26403F, 0xFFC9DEDA, 0xF2A9BFBA, 0xFFC0D3CE, 0xFF577470, 0xFF233B3A, 0xF2789592, 0xFF4F7461, 0xFF3C5C4E, 0xFF5D8467, 0xFF426653},
        {0xFF8A7858, 0xFF4A3B28, 0xFFE9D6A8, 0xF2C6B38F, 0xFFD4C4A0, 0xFF84714F, 0xFF4F4630, 0xF2A89570, 0xFF86673F, 0xFF6B5030, 0xFFA17F50, 0xFF7E6039},
    };
    private static final int[][] DIM = {
        {0xFF10151C, 0, 0, 0xE61D252F, 0xF0263140, 0xFF354252, 0xFFA5B0BC, 0xF20F141B, 0xFF2C3848, 0xFF1C2531, 0xFF3E4C5F, 0xFF27323F},
        {0xFF121712, 0, 0, 0xE6212821, 0xF02A332A, 0xFF3B483A, 0xFFA9B5A5, 0xF2111511, 0xFF24331F, 0xFF1A2618, 0xFF2F4329, 0xFF1F2E1D},
        {0xFF1A130D, 0, 0, 0xE62B211A, 0xF0372A20, 0xFF4B3A2B, 0xFFBDAC98, 0xF217110C, 0xFF3A2A1A, 0xFF291D12, 0xFF4B3722, 0xFF332516},
        {0xFF0E1617, 0, 0, 0xE61A2627, 0xF0223132, 0xFF304546, 0xFFA0B3B2, 0xF20D1415, 0xFF1B2F2A, 0xFF14231F, 0xFF243D35, 0xFF192C26},
        {0xFF161514, 0, 0, 0xE6262624, 0xF02F2E2B, 0xFF3D3D3A, 0xFFB0AEA5, 0xF2141413, 0xFF33281B, 0xFF241C13, 0xFF423422, 0xFF2D2317},
    };
    /** The three standing washes of the dim theme. */
    static final int[][] DIM_WASH = {
        {0xFF4F7299, 0xFF8FA9C4, 0xFF2C3744}, {0xFF7C9A5E, 0xFFC98AA6, 0xFF2F3A2E}, {0xFFD98A3C, 0xFFD4A24F, 0xFF3D3022},
        {0xFF3F8580, 0xFF6F9AA8, 0xFF283A3A}, {0xFFD97757, 0xFFD4A27F, 0xFF3A3835},
    };
    /** What the washes of the day are picked from. */
    static final int[][] MOODS = {
        {0xFF9FC4E0, 0xFF6F93B8, 0xFFA9A5CC, 0xFFC9DCEA, 0xFFB48CA4, 0xFF6E9C98},   // ice, steel, lilac, frost, dusk rose, pine
        {0xFFE3A3B8, 0xFFB9CF8A, 0xFFF0D88A, 0xFFA9CBE0, 0xFFC9A9D6, 0xFF8DB88B},   // blossom, shoot, primrose, sky, lilac, leaf
        {0xFFF2B04C, 0xFFE07A3F, 0xFFE8CF7A, 0xFFD9604A, 0xFFC9A050, 0xFF8FB3A0},   // mango, terracotta, straw, chilli, ochre, neem
        {0xFF5FA39A, 0xFF4F86A6, 0xFF86A86A, 0xFF7C8FB8, 0xFF9DC4C0, 0xFF6B7F8C},   // teal, rain, moss, storm, mist, slate
        {0xFFD97757, 0xFFD4A27F, 0xFF788C5D, 0xFF6A9BCC, 0xFFC46686, 0xFFCBCADB, 0xFFBCD1CA},   // clay, kraft, olive, sky, fig, heather, cactus
    };

    private Look() {}

    static int of(int look, boolean dim, int which) { return (dim ? DIM : LIGHT)[look][which]; }
}
