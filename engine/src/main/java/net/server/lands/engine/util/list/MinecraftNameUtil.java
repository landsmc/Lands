package net.server.lands.engine.util.list;

import net.server.lands.engine.Engine;

public class MinecraftNameUtil {

    private static final String VOWELS = "aeiouy";
    private static final String CONSONANTS = "bcdfghklmnprstvwz";

    public static String generateRandomName(int maxChars) {
        String name;
        do {
            name = generateName();
        } while (name.length() > maxChars);
        return name;
    }

    private static String generateName() {
        StringBuilder name = new StringBuilder();
        int nameLength = Engine.getRandom().nextInt(4) + 5;
        int usedVowels = 0;
        int usedConsonants = 0;
        String lastLetter = "";

        for (int i = 0; i < nameLength; i++) {
            String nextLetter = generateLetter(lastLetter, usedVowels, usedConsonants);
            name.append(nextLetter);
            lastLetter = nextLetter;
            if (isVowel(nextLetter)) {
                usedVowels++;
                usedConsonants = 0;
            } else {
                usedConsonants++;
                usedVowels = 0;
            }
        }

        applyCapitalization(name);

        addNumbers(name);

        applyLetTransformations(name);

        applySpecialCases(name);

        return name.toString();
    }

    private static String generateLetter(String lastLetter, int usedVowels, int usedConsonants) {
        String nextLetter;
        if (usedVowels < 2 && (Engine.getRandom().nextBoolean() || usedConsonants == 1)) {
            nextLetter = generateRandomLetter(VOWELS, lastLetter);
        } else {
            nextLetter = generateRandomLetter(CONSONANTS, lastLetter);
        }
        return nextLetter;
    }

    private static String generateRandomLetter(String source, String lastLetter) {
        String nextLetter;
        do {
            int index = Engine.getRandom().nextInt(source.length());
            nextLetter = String.valueOf(source.charAt(index));
        } while (nextLetter.equals(lastLetter));
        return nextLetter;
    }

    private static void applyCapitalization(StringBuilder name) {
        int capitalMode = Engine.getRandom().nextInt(3);
        if (capitalMode == 1) {
            name.setCharAt(0, Character.toUpperCase(name.charAt(0)));
        } else if (capitalMode == 2) {
            for (int i = 0; i < name.length(); i++) {
                if (Engine.getRandom().nextInt(4) == 1) {
                    name.setCharAt(i, Character.toUpperCase(name.charAt(i)));
                }
            }
        }
    }

    private static void addNumbers(StringBuilder name) {
        if (Engine.getRandom().nextBoolean()) {
            int numberLength = Engine.getRandom().nextInt(3) + 1;
            int nextNumber = Engine.getRandom().nextInt(9) + 1;
            for (int i = 0; i < numberLength; i++) {
                name.append(nextNumber);
            }
        }
    }

    private static void applyLetTransformations(StringBuilder name) {
        if (!name.toString().contains("0") && Engine.getRandom().nextBoolean()) {
            String[] letReplacements = {"a", "e", "g", "h", "i", "o", "s", "l"};
            String[] letSymbols = {"4", "3", "6", "4", "1", "0", "5", "7"};

            for (int i = 0; i < letReplacements.length; i++) {
                int index = name.indexOf(letReplacements[i]);
                while (index != -1) {
                    name.replace(index, index + 1, letSymbols[i]);
                    index = name.indexOf(letReplacements[i], index + 1);
                }
            }
        }
    }

    private static void applySpecialCases(StringBuilder name) {
        int special = Engine.getRandom().nextInt(9);
        if (special == 3) {
            name.insert(0, "xX").append("Xx");
        } else if (special == 4) {
            name.append("HG");
        } else if (special == 5) {
            name.append("PvP");
        }
    }

    private static boolean isVowel(String letter) {
        return VOWELS.contains(letter);
    }
}
