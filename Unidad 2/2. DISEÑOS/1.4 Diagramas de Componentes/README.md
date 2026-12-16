# 1.4 Diagramas de Componentes

| Archivo | Contenido |
|---|---|
| `Componentes_AgendaMed.puml` | Componentes del frontend (un portal por rol) y del backend (un componente por módulo del SRS), sus dependencias y los servicios externos |

Regla de dependencias: CIT depende de DIS, PAC y PAG, nunca al revés; REP solo lee. Así un cambio en reportes no afecta el agendamiento.
