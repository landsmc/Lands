package net.server.lands.engine.controller.list;

import net.server.lands.engine.Engine;
import net.server.lands.engine.controller.Controller;
import net.server.lands.engine.profile.member.Member;
import net.server.lands.engine.server.enums.ServerType;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class MemberController extends Controller<String, Member> {

    @Override
    public void save(Member member) {
        String memberId = member.getClass().getSimpleName().split("Member")[0].toLowerCase();

        getCache().put(memberId + ":" + member.getId(), member);
    }

    public <T extends Member> T of(UUID id, Class<T> generic) {
        String memberId = generic.getSimpleName().split("Member")[0].toLowerCase();

        Member member = of(memberId + ":" + id);

        return member != null ? generic.cast(member) : null;
    }

    public Member of(UUID id, ServerType server) {
        Member member = null;

        // Ex: PracticeMember -> Server (PRACTICE) -> Practice
        for (String key : getCache().keySet()) {

            if (key.toLowerCase().startsWith(server.name().toLowerCase())) {
                member = of(key + ":" + id);
                break;
            }
        }

        // Buscar no banco de dados
        if (member == null) {

            switch (server) {
                case PRACTICE:
                    member = Engine.getPracticeData().of(id);
                    break;
                case PVP:
                    member = Engine.getPvpData().of(id);
                    break;
                case AQUATIC:
                    member = Engine.getAquaticData().of(id);
                    break;
            }

        }

        return member;
    }

    public <T extends Member> T of(String name, Class<T> generic) {
        return list(generic)
                .stream().filter(member -> member.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public <T extends Member> void remove(UUID id, Class<T> memberClass) {
        String memberId = memberClass.getSimpleName().split("Member")[0].toLowerCase();

        getCache().remove(memberId + ":" + id);
    }

    public <T extends Member> List<T> list(Class<T> generic) {
        return list()
                .stream().filter(obj -> obj != null && generic.isAssignableFrom(obj.getClass()))
                .map(generic::cast)
                .collect(Collectors.toList());
    }

    public <T extends Member> List<T> list(Class<T> generic, Predicate<T> filter) {
        return list(generic).stream().filter(filter).collect(Collectors.toList());
    }
}