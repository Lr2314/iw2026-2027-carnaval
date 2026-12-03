package com.iwcarnaval.agrupacion;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** DTO de formulario: figuras obligatorias y autoría de la inscripción, por identificador de persona. */
public class FigurasForm {

    private UUID representanteLegalId;
    private UUID portavozId;
    private UUID direccionMusicalId;
    private UUID direccionEscenicaId;
    private Set<UUID> autoresLetraIds = new HashSet<>();
    private Set<UUID> autoresMusicaIds = new HashSet<>();

    public UUID getRepresentanteLegalId() { return representanteLegalId; }
    public void setRepresentanteLegalId(UUID id) { this.representanteLegalId = id; }

    public UUID getPortavozId() { return portavozId; }
    public void setPortavozId(UUID id) { this.portavozId = id; }

    public UUID getDireccionMusicalId() { return direccionMusicalId; }
    public void setDireccionMusicalId(UUID id) { this.direccionMusicalId = id; }

    public UUID getDireccionEscenicaId() { return direccionEscenicaId; }
    public void setDireccionEscenicaId(UUID id) { this.direccionEscenicaId = id; }

    public Set<UUID> getAutoresLetraIds() { return autoresLetraIds; }
    public void setAutoresLetraIds(Set<UUID> ids) { this.autoresLetraIds = new HashSet<>(ids); }

    public Set<UUID> getAutoresMusicaIds() { return autoresMusicaIds; }
    public void setAutoresMusicaIds(Set<UUID> ids) { this.autoresMusicaIds = new HashSet<>(ids); }
}
