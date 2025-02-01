package net.server.lands.engine.api.skin.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ChatColor;
import net.server.lands.engine.Engine;
import net.server.lands.engine.api.skin.Skin;
import net.server.lands.engine.api.skin.library.SkinLibrary;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static net.server.lands.engine.util.list.TimeUtil.convertCreatedAt;
import static java.util.Arrays.asList;

@Getter
@RequiredArgsConstructor
public enum SkinCollection {

    MORTAL_KOMBAT("Mortal Kombat", ChatColor.RED, asList(
            new SkinLibrary(SkinGender.MALE, "Scorpion", convertCreatedAt("12/01/2025"), "eyJ0aW1lc3RhbXAiOjE1NjIxODk4MjUyMDksInByb2ZpbGVJZCI6IjkxZjA0ZmU5MGYzNjQzYjU4ZjIwZTMzNzVmODZkMzllIiwicHJvZmlsZU5hbWUiOiJTdG9ybVN0b3JteSIsInNpZ25hdHVyZVJlcXVpcmVkIjp0cnVlLCJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDdlMjg0MGIzOTljZmU5NDYzMmYwMWRkNDI1MTFjYjg5ZTViYjg4NThhOTJiNDc5YTRhZjk3ZjQ4NzU2OGUzYyJ9fX0=", "NF4X56t73qKwPyi0/FPgyY8vXPN2eUCKRTnvktBkjVlFQd6SZIWeZRf2rw8XGy+GUl+6gteLhv7jNkYXKj931Xpiko4ZbXt7zfgM67lSXlR1MU5V8HuwPMf+86Pka05AhFEjBxFTPrfnNpbxC6qD1Qii9c+lQzkCnGlEZlA77iYnOWkMdNGGeTkCP9F4NGN399AHTBNpfPVqywf0OjrJbjICOaTAfgyRrb7sfH0o+80raf58B8bxuAq9DEChbwCPssvUYTY3YjWJBv3Ef2TetSs4kuqSicO2StF5OBN4SWUv5cUaYGDaor8yN/Q40wFAHvZaYzLjdDkBqWjkxAwUMl4qQQ0vOufP295eKPSEMoF7ad6cF/Lv7WurpXVaMSlPZQf4U/aeSaEulkT0DcgG/TSpBZUZVpERd25lqNPhhSRzyPcqUsYXyHZ05tBjG1NW5Ry0YmALRcD+WeaWewnFUN9xrc0HIhhZs6GOcqvx9NdCUUp8stS7Oo/dykEcaBAZfMhmETK7frBa8v2WLuCmEN/zZ95CIUZBmfwgEPJDqLwouj74MJEG4UxUvAJlxBLFrC6UkGCf8/aJ7Kypdv3A9kj/FrruSQ2tpUysafWYP+dfCTfYh2FzGWsB1Jy8oJ1H7OIx16TvQrWMtWA4+QbpsJ/20aW/ISbu6Q4rpjedwBU="),
            new SkinLibrary(SkinGender.MALE, "Sub-Zero", convertCreatedAt("14/01/2025"), "ewogICJ0aW1lc3RhbXAiIDogMTYyMjk0Nzg2Njc2NCwKICAicHJvZmlsZUlkIiA6ICJmOTJiZDcxNGE0NmE0MmQ0OTQ1ZjdiMGNmNzExMDllNiIsCiAgInByb2ZpbGVOYW1lIiA6ICJzaGlrb2xpbmsiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTgxZWMxNGQ0YmRmODlmNzBmOTA2ZGY1NzJhOWI0OGVkYzYzMDE4ODYwNzQ0OWE5ODIyMTY3MGJmYmNiODFiNiIKICAgIH0KICB9Cn0=", "v6LM6Yc9FHQLmoYqMMWhYc7k0flkDP7Hi2D32XwH7lhouZ7hEFBE4p5DNX5kGnSqTSreIW7skDn9+PZgmktOIluuWV5rNY0KJazNbvfs3szmvZWIqdjJZwRXtVLNIGl3YZDCJmcBx3BrV838UdiZhE9CgaaCV2yg0Wq39cw0VEh6MCvJwdPuX1MyvBnIsXk/1e/hYi1sPbfnguQwIqWQj8t7YtTsYXdl3/gF9NR9JemPNz7gl4O30IhjxBtz/zI6ThAViaDNxf2rBhg+KGvZV1vTZyv0yRWDuk3vuSTyFyzgXyF04oheX7vIxkR9f8fjbO9RZUEYAJ04JFcSeTvJAneUYbZuK9HpSdpBEa+duEsK5kkOwdTjqjUqlpYr+GBhkvtWaxT0wBhpLaBbwY+SeGXEcMXD2EOvOtB0lh6J+082zm2I0AdNrml9Xod4R7ZvL93dIi70Wl4/8A/joCsr0QbL/COX2sZpGSTBfKT00v44kdk9gKLCHyI5bo+1UZlPr6pwbMwgq4WLJ/Z2O7XLXbg7grqdMVHW4BiLuItegu1af/MlaQl42iyaiw+Qjz5QANBnlxT32Sq95E5OkrjVD85LMD8YhiEJokkYTRN97xt8A2j/QaGb0Vi14vXejqtHkM2ikI20tB7gqiVcwFUjWxUhckeFK8Vg7G7I22C/I10=")
    )),
    NANATSU_NO_TAIZAI("Nanatsu no Taizai", ChatColor.YELLOW, asList(
            new SkinLibrary(SkinGender.MALE, "Meliodas", convertCreatedAt("20/01/2025"), "ewogICJ0aW1lc3RhbXAiIDogMTYwMjY5ODk2MTkzNiwKICAicHJvZmlsZUlkIiA6ICI1YzhkYzcyODY2YTk0ZWVlOThkZGZjODI0ZDM4ZDU4OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJQQVBBX1ZFU0VNSVIiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzVlZDAzYjIwZDYyMmNiMDZlOTQ3N2ZhYjE2MTYxMzYzY2I3YjRmMDc3MWRiZGZiMDA5MzhlY2M0NzI5MTkxNiIKICAgIH0KICB9Cn0=", "G+Z/H+orPKO9NMpKiVyxNTIjct8EToxQvaUZ94aR10DHmd4EWt14Plzswzb9WV1PChSexda2QXZ66Lro4aicviY+0+l1NyAqmThIkuJJL85OyOCjtLsLKXTi1y1jxFkMcsLF6grhP/C3yDMv4/5aZuv2QHNNKIJZ2V8EBgYb7wuCn48l7b/f8AcsRkgseF6TXeAqR0NQ9WUPY6mbwCOYMbHfOkD18coNDQOEUUdgdWG8ivknrURs9I9UgB28qfSC/bLNT9dOnTukJ3cEYLa5DngL7wIJo8vBuoaRp2+BMztgsjmJ3EfuaUZNqJfg62Ff95Xb/zLN9ABpNYbUm04dC3OX8Z0Bfg8Xxyl0ZEioD+FfKr5ThWvkYPQ1UdF5S45iKvenaYAtcXxO0/JmiVT4a1ksCu99w4O2jZBEc1NAyExyhjq44uioUhvJMs8NQ4oC9eoNgzpB7e0XAG61D7ycOVYzW0I5x47vmXD0dCHnPrPpGSq4PgXd6FiGkscrDPnEhjCYAbgCHRp5sOL3B2dSEQX/BC1FMOnvNGvDzcEPDTrbrDq1K4NncCaHkELecJq0ZGe9Xn0QO6ow0XpVUW2Q3v1ltqeiYS3mryAmXnftrzXd50LaeivUwZUJkZcQf+AGtQzMp+hZHgssCibJ8yJXATmT5dbJs888pu4tt3qs31o="),
            new SkinLibrary(SkinGender.MALE, "Ban", convertCreatedAt("21/01/2025"), "ewogICJ0aW1lc3RhbXAiIDogMTYxNDA0Njg1NTY4OCwKICAicHJvZmlsZUlkIiA6ICIxNzhmMTJkYWMzNTQ0ZjRhYjExNzkyZDc1MDkzY2JmYyIsCiAgInByb2ZpbGVOYW1lIiA6ICJzaWxlbnRkZXRydWN0aW9uIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2IwN2NhODNmM2FlNDJjYzIyYjRlYjRkNzM5MTFlYWVlNTRkMjRjYmQ3NDM5OWJiN2ZkNDhhNzAzM2IxZTgyOGIiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==", "H7XLNNsy8HOJeqPen2RA+aM/uhp2UKQCc3jpO+C6FJvDQUxM0z9QZB6odmxeXPel5rffsmg38bF5zKekm6B6JYizUFq9fx8GUlrYkm/S6aSx1+QgQg64VvTzRHXB/JlXPjsrF88UU0ObxIiUkzD7Swa1HxRCV8tbAUzrRFyzwvam1DtJ0Zkd/EyNg1RI9ohHl0gt8U64GsqJdwAz5U3Jg8voMida5H9XkxqbSxmSRHLqA+MjlO0zekdbbfuTdbY3SN/V3dkY1iFj1iDcG+e939zdIFi2NT1Yr1AGY1HqBwwGXp4ghkQGVEMZx1TrafpsNj1raayhyYtNRwJbgy3AdKweyGbgDYdacb8iRM1WeI7VAZ7D4C7c5sQAvHY/A3VqCGPOwiWxvTq33sgjrck5OoWi+WQc53UgVRKoBZ9dq8+aM+XFrbeGD98O3Z8+p/SJNLMs3pX0WJalBYEmaQao5mJNFxYiRusmZSKkU1LM6KJ0ENBe+wFSrkVwyMzV6tBFQbJz+xE/k0LU1zCWlhJ1lwRmKC8GjQcfcQW6nYr9u3L0ygobDggSLMJTOB0PxueLTrsCKrk+c8zz5HRAl8fYyadvdTW1WCa7jA0BMiQ1QXDLBN8KJMCWPj/XHwyfRQa6/wYwR/CLQpOIZE2VXVuo6XqoSOdRNfb1y8qOrOOL5/g=")
    ));

    private final String name;
    private final ChatColor color;

    private final List<SkinLibrary> skinList;

    public static SkinCollection fromName(String name) {
        return Arrays.stream(values())
                .filter(collection -> collection.name().equalsIgnoreCase(name) || collection.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public static List<SkinLibrary> getTotalSkins() {
        return Arrays.stream(values())
                .filter(collection -> collection.getSkinList() != null && !collection.getSkinList().isEmpty())
                .flatMap(collection -> collection.getSkinList().stream())
                .collect(Collectors.toList());
    }

    public static Skin getRandomSkin() {
        SkinLibrary library = getTotalSkins().get(Engine.getRandom().nextInt(getTotalSkins().size()));

        return new Skin(library.getCategory(), library.getId(), library.getName(), library.getTexture());
    }

    public String getColoredName() {
        return color + name;
    }

    public String getIcon() {
        if (skinList == null || skinList.isEmpty())
            return getRandomSkin().getValue();

        return skinList.get(0).getValue();
    }
}
