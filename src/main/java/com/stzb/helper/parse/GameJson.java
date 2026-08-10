package com.stzb.helper.parse;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.lang.reflect.Field;

/**
 * 游戏协议 JSON（snake_case）与 Java 字段（camelCase / *ID）的 Gson 映射。
 * 例：battleID → battle_id，attackName → attack_name。
 */
public final class GameJson {

    public static final Gson GSON = new GsonBuilder()
            .setFieldNamingStrategy(GameJson::toSnakeCase)
            .create();

    private GameJson() {
    }

    static String toSnakeCase(Field field) {
        String name = field.getName();
        // battleID / blockID → …Id，再转 snake，得到 battle_id 而非 battle_i_d
        if (name.endsWith("ID") && name.length() > 2) {
            name = name.substring(0, name.length() - 2) + "Id";
        }
        StringBuilder sb = new StringBuilder(name.length() + 4);
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0) {
                    sb.append('_');
                }
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
