package util;

public final class Terbilang {

    private static final String[] S = {
        "", "satu", "dua", "tiga", "empat", "lima", "enam",
        "tujuh", "delapan", "sembilan", "sepuluh", "sebelas"
    };

    private Terbilang() {
    }

    public static String rupiah(long n) {
        if (n == 0) return "Nol rupiah";
        String t = angka(n).trim().replaceAll("\\s+", " ");
        return Character.toUpperCase(t.charAt(0)) + t.substring(1) + " rupiah";
    }

    private static String angka(long n) {
        if (n < 12) return S[(int) n];
        if (n < 20) return angka(n - 10) + " belas";
        if (n < 100) return angka(n / 10) + " puluh " + angka(n % 10);
        if (n < 200) return "seratus " + angka(n - 100);
        if (n < 1000) return angka(n / 100) + " ratus " + angka(n % 100);
        if (n < 2000) return "seribu " + angka(n - 1000);
        if (n < 1_000_000L) return angka(n / 1000) + " ribu " + angka(n % 1000);
        if (n < 1_000_000_000L) return angka(n / 1_000_000L) + " juta " + angka(n % 1_000_000L);
        if (n < 1_000_000_000_000L) return angka(n / 1_000_000_000L) + " miliar " + angka(n % 1_000_000_000L);
        return angka(n / 1_000_000_000_000L) + " triliun " + angka(n % 1_000_000_000_000L);
    }
}