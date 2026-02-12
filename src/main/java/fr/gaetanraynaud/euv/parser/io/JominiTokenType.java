package fr.gaetanraynaud.euv.parser.io;

import java.util.Arrays;

public enum JominiTokenType {
    EQUALS(0x0001),
    OPEN_OBJECT(0x0003),
    CLOSE_OBJECT(0x0004),
    INT_32(0x000C),
    FLOAT_32(0x000D),
    BOOLEAN(0x000E),
    QUOTED_STRING(0x000F),
    UINT_32(0x0014),
    UNQUOTED_STRING(0x0017),
    UINT_64(0x029C),
    FLOAT_64(0x0167),
    RGB(0x0243),
    INT_64(0x0317),
    LOOKUP_UINT_16(0x0D3E),
    LOOKUP_UINT_8(0x0D40),
    LOOKUP_UINT_24(0x0D41),
    LOOKUP_UINT_8_BIS(0x0D43),
    LOOKUP_UINT_16_BIS(0x0D44),
    CONST_0(0x0d47),
    //Int with fixed length of 5
    INT_8_5(0x0d48),
    INT_16_5(0x0d49),
    INT_24_5(0x0d4A),
    INT_32_5(0x0d4B),
    INT_40_5(0x0d4C),
    INT_48_5(0x0d4D),
    INT_56_5(0x0d4E),
    //Negative int with fixed length of 5
    N_INT_8_5(0x0dFf),
    N_INT_16_5(0x0d50),
    N_INT_24_5(0x0d51),
    N_INT_32_5(0x0d52),
    N_INT_40_5(0x0d53),
    N_INT_48_5(0x0d54),
    N_INT_56_5(0x0d55),
    UNKNOWN(-1);

    private static final JominiTokenType[] LOOKUP;
    private static final int MAX_ID;

    static {
        int max = 0;
        for (JominiTokenType type : values()) {
            if (type.id > max) {
                max = type.id;
            }
        }

        MAX_ID = max;
        LOOKUP = new JominiTokenType[MAX_ID + 1];

        Arrays.fill(LOOKUP, UNKNOWN);

        for (JominiTokenType type : values()) {
            if (type.id >= 0) {
                LOOKUP[type.id] = type;
            }
        }
    }

    private final int id;

    JominiTokenType(int id) {
        this.id = id;
    }

    public static JominiTokenType fromId(int id) {
        if (id < 0 || id > MAX_ID) {
            return UNKNOWN;
        }

        return LOOKUP[id];
    }

    public int getId() {
        return id;
    }
}
