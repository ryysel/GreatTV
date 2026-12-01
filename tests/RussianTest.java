package io.github.ryysel.greattv;
public final class RussianTest {
    public static void main(String[] args) {
        if (!Russian.text("All Apps").equals("Все приложения")) throw new AssertionError("translation");
        if (!Russian.text("unmapped").equals("unmapped")) throw new AssertionError("fallback");
        int[] n = {1, 2, 5, 11, 14, 21, 22, 25, 111};
        String[] expected = {"сезон", "сезона", "сезонов", "сезонов", "сезонов", "сезон", "сезона", "сезонов", "сезонов"};
        for (int i = 0; i < n.length; i++)
            if (!Russian.plural(n[i], "сезон", "сезона", "сезонов").equals(expected[i])) throw new AssertionError("plural " + n[i]);
        if (!Russian.text("12 min ago").equals("12 мин назад")) throw new AssertionError("time");
        if (!Russian.text("OK adds or removes (up to 8). ← → change the order.").equals("OK — добавить или убрать (до 8). ← → меняют порядок.")) throw new AssertionError("dynamic");
        System.out.println("Russian translation tests passed");
    }
}
