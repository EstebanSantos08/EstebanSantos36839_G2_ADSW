# Plan y casos de prueba — AgendaMed Renacer

| Campo | Detalle |
|---|---|
| Proyecto | AgendaMed Renacer · ADSW NRC 36839 · Grupo 2 |
| Responsable | Maycol Celi |
| Jira | Epic Pruebas ([G2-11](https://maycolgomez02.atlassian.net/browse/G2-11)), Sprint 6 |
| Base | Criterios de aceptación del SRS v4.0 y de la errata v4.1 (`../1.0 Especificación RS/Errata_SRS_v4.0_G2.md`) |
| Casos funcionales | 151 (uno por criterio de aceptación de los 39 RF) |
| Casos no funcionales | 9 |
| Matriz completa | `G2_Casos_de_Prueba_AgendaMed.xlsx` |

## 1. Objetivo

Comprobar que cada requisito funcional cumple todos sus criterios de aceptación y que el sistema cumple los RNF medibles. Cada caso de prueba se identifica como `CP-<módulo>-<nn>-<CA>`, por ejemplo `CP-CIT-02-03` verifica el CA-03 de RF-CIT-02. Así la trazabilidad RF → CA → caso de prueba es directa.

## 2. Alcance

- **Incluye:** los 39 RF (SIS, CFG, PAC, CIT, PAG, DIS, REP), los CA agregados por la errata (RF-PAC-04 CA-05 y CA-06, RF-PAC-05 CA-04 y CA-05, RF-DIS-04 CA-05) y los RNF con criterios medibles (RNF-01, 02, 04, 06, 11 y 13).
- **No incluye:** integración con historias clínicas (fuera de alcance del SRS, §1.7) ni la facturación electrónica del SRI.

## 3. Estrategia y niveles

| Nivel | Qué se prueba | Herramienta (stack Java 17 + Spring Boot) |
|---|---|---|
| Unitaria | Reglas de dominio: módulo 10 de la cédula, máquina de estados de la cita, Builder, clonación (Prototype), cálculos de reportes | JUnit 5 + AssertJ |
| Integración | Repositorios, transacciones, bloqueo de slots, adaptadores de pago/correo/SMS con dobles de prueba | Spring Boot Test + Testcontainers (PostgreSQL) + Mockito |
| API | Endpoints REST y control de acceso por rol (RF-SIS-05) | Spring MockMvc / REST Assured |
| Aceptación (E2E) | Flujos completos por rol sobre el frontend | Playwright |
| Rendimiento y concurrencia | RNF-02 y RNF-04 | k6 |
| Usabilidad y accesibilidad | RNF-01 | Prueba con 5 usuarios + Lighthouse / axe |

## 4. Criterios de entrada y salida

- **Entrada:** RF con CA aprobados (errata v4.1), diseño de clases y ER disponibles, datos de prueba cargados (3 sucursales, 5 especialidades, 15 médicos, 30 pacientes).
- **Salida:** 100 % de los casos de prioridad Imprescindible ejecutados y aprobados; ningún defecto crítico abierto; defectos registrados en `../1.7 Reporte de errores/`.

## 5. Datos de prueba

| Dato | Valor válido | Valor inválido |
|---|---|---|
| Cédula (módulo 10) | 1710034065 | 1710034060, 123456789 |
| Celular | 0987654321 | 9876543210, 098765432 |
| Correo | ana.torres@correo.com | ana.torres@, ana@correo |
| Teléfono de sucursal | 022345678, 0987654321 | 22345678 |
| Código de consultorio | CON-01 | C-1, CON-1 |
| Tarifa | 35.00 | 0, 35.123 |

## 6. Casos de prueba funcionales

| ID | RF | Jira | CA | Nivel | Dado | Cuando | Entonces |
|---|---|---|---|---|---|---|---|
| CP-SIS-01-01 | RF-SIS-01 | G2-13 | CA-01 | Integración + rendimiento | El usuario ingresa un correo y una contraseña correctos | Envía el formulario | El sistema lo redirige al panel de su rol en un máximo de 2 segundos. |
| CP-SIS-01-02 | RF-SIS-01 | G2-13 | CA-02 | Integración (Adapter simulado) | El usuario ingresa credenciales incorrectas | Envía el formulario | El sistema muestra 'Correo o contraseña incorrectos' sin indicar cuál de los dos campos falló. |
| CP-SIS-01-03 | RF-SIS-01 | G2-13 | CA-03 | Integración (Adapter simulado) | El usuario acumula 3 intentos fallidos consecutivos | Confirma el tercer intento | El sistema bloquea la cuenta durante 15 minutos, envía un correo de aviso e impide el inicio de sesión aunque las credenciales posteriores sean correctas. |
| CP-SIS-01-04 | RF-SIS-01 | G2-13 | CA-04 | Unitaria + aceptación | Una cuenta bloqueada temporalmente | Transcurren los 15 minutos | El sistema permite nuevamente el intento de inicio de sesión. |
| CP-SIS-01-05 | RF-SIS-01 | G2-13 | CA-05 | Unitaria + aceptación | Una cuenta que registra su cuarto bloqueo dentro de 24 horas | Se produce el bloqueo | El sistema la mantiene bloqueada y muestra 'Cuenta bloqueada. Contacte al administrador' hasta su desbloqueo manual. |
| CP-SIS-01-06 | RF-SIS-01 | G2-13 | CA-06 | Unitaria + aceptación | Una cuenta inactiva | Su titular intenta iniciar sesión con credenciales correctas | El sistema rechaza el acceso. |
| CP-SIS-02-01 | RF-SIS-02 | G2-14 | CA-01 | Unitaria + aceptación | Un usuario autenticado | Selecciona 'Cerrar Sesión' | El sistema invalida el token, elimina la cookie y lo redirige a la pantalla de inicio de sesión. |
| CP-SIS-02-02 | RF-SIS-02 | G2-14 | CA-02 | Unitaria + aceptación | Un usuario sin actividad durante 13 minutos | Se cumple ese lapso | El sistema muestra la advertencia de cierre con la opción 'Continuar'. |
| CP-SIS-02-03 | RF-SIS-02 | G2-14 | CA-03 | Unitaria + aceptación | El usuario selecciona 'Continuar' en la advertencia | Confirma | El sistema reinicia el contador de inactividad. |
| CP-SIS-02-04 | RF-SIS-02 | G2-14 | CA-04 | Unitaria + aceptación | Un usuario sin actividad durante 15 minutos | Se cumple ese lapso | El sistema cierra la sesión automáticamente. |
| CP-SIS-02-05 | RF-SIS-02 | G2-14 | CA-05 | Unitaria + aceptación | Un formulario en curso al momento del cierre automático | El mismo usuario vuelve a iniciar sesión | El sistema le ofrece recuperar el borrador guardado. |
| CP-SIS-03-01 | RF-SIS-03 | G2-15 | CA-01 | Integración (Adapter simulado) | Un usuario solicita el restablecimiento con un correo registrado | Confirma la solicitud | El sistema envía el enlace en un máximo de 1 minuto. |
| CP-SIS-03-02 | RF-SIS-03 | G2-15 | CA-02 | Integración (Adapter simulado) | Se solicita el restablecimiento con un correo no registrado | Se confirma la solicitud | El sistema muestra el mismo mensaje genérico y no envía ningún correo. |
| CP-SIS-03-03 | RF-SIS-03 | G2-15 | CA-03 | Unitaria + aceptación | Un enlace generado hace más de 1 hora o ya utilizado | El usuario lo abre | El sistema muestra 'El enlace ha expirado, solicite uno nuevo' y no permite el cambio. |
| CP-SIS-03-04 | RF-SIS-03 | G2-15 | CA-04 | Integración (Adapter simulado) | Un enlace vigente | El usuario define una contraseña que cumple la política de RF-SIS-01 | El sistema la actualiza, cierra las sesiones activas y envía un correo de confirmación. |
| CP-SIS-04-01 | RF-SIS-04 | G2-16 | CA-01 | Unitaria + aceptación | El formulario de registro de usuario | Falta algún campo obligatorio | El sistema rechaza el registro señalando el campo faltante. |
| CP-SIS-04-02 | RF-SIS-04 | G2-16 | CA-02 | Integración (Adapter simulado) | Un correo electrónico ya registrado por otra cuenta | Se intenta guardar | El sistema rechaza el registro mostrando 'Correo ya registrado'. |
| CP-SIS-04-03 | RF-SIS-04 | G2-16 | CA-03 | Integración (Adapter simulado) | Un registro con datos válidos y un rol asignado | Se guarda | El sistema crea la cuenta y envía la contraseña temporal al correo del usuario. |
| CP-SIS-04-04 | RF-SIS-04 | G2-16 | CA-04 | Unitaria + aceptación | Un usuario con contraseña temporal | Inicia sesión por primera vez | El sistema le exige definir una nueva contraseña antes de continuar. |
| CP-SIS-04-05 | RF-SIS-04 | G2-16 | CA-05 | Unitaria + aceptación | Un usuario activo | El Administrador lo inactiva | El sistema impide su inicio de sesión sin eliminar su historial. |
| CP-SIS-04-06 | RF-SIS-04 | G2-16 | CA-06 | Unitaria + aceptación | Una cuenta bloqueada | El Administrador la desbloquea sin registrar la observación de verificación | El sistema rechaza la acción. |
| CP-SIS-04-07 | RF-SIS-04 | G2-16 | CA-07 | Unitaria + aceptación | Solo existe un Administrador activo | Se intenta inactivar su cuenta | El sistema rechaza la acción. |
| CP-SIS-05-01 | RF-SIS-05 | G2-17 | CA-01 | Unitaria + aceptación | Un usuario con rol Paciente | Inicia sesión | El sistema habilita únicamente su portal con sus propios datos y citas. |
| CP-SIS-05-02 | RF-SIS-05 | G2-17 | CA-02 | Unitaria + aceptación | Un usuario con rol Recepcionista | Inicia sesión | El sistema habilita Gestionar Pacientes, Gestionar Citas y Procesar Pago en Caja. |
| CP-SIS-05-03 | RF-SIS-05 | G2-17 | CA-03 | Unitaria + aceptación | Un usuario con rol Médico | Inicia sesión | El sistema habilita su disponibilidad, su agenda y la búsqueda e historial de sus pacientes, sin datos de pago. |
| CP-SIS-05-04 | RF-SIS-05 | G2-17 | CA-04 | Unitaria + aceptación | Un usuario con rol Administrador | Inicia sesión | El sistema habilita Administrar Sistema, Configurar Clínica, Registrar Reembolso y Generar Reportes. |
| CP-SIS-05-05 | RF-SIS-05 | G2-17 | CA-05 | Unitaria + aceptación | Un usuario con rol Director General | Inicia sesión | El sistema habilita únicamente Generar Reportes. |
| CP-SIS-05-06 | RF-SIS-05 | G2-17 | CA-06 | Unitaria + aceptación | Cualquier usuario autenticado | Intenta acceder a un módulo no autorizado para su rol | El sistema rechaza el acceso mostrando 'No tiene permisos para acceder a este módulo' y registra el intento en la auditoría. |
| CP-SIS-06-01 | RF-SIS-06 | G2-18 | CA-01 | Integración + rendimiento | El Administrador en la bitácora | Aplica filtros combinados de usuario, acción, resultado y rango de fechas | El sistema muestra solo los registros que cumplen todos los criterios en un máximo de 3 segundos. |
| CP-SIS-06-02 | RF-SIS-06 | G2-18 | CA-02 | Unitaria + aceptación | Un rango de fechas con fecha inicio posterior a la fecha fin | Se aplica el filtro | El sistema rechaza la búsqueda indicando rango inválido. |
| CP-SIS-06-03 | RF-SIS-06 | G2-18 | CA-03 | Unitaria + aceptación | Un registro de auditoría | Cualquier usuario intenta modificarlo o eliminarlo | El sistema no ofrece ni permite esa operación. |
| CP-CFG-01-01 | RF-CFG-01 | G2-19 | CA-01 | Unitaria + aceptación | El formulario de sucursal | El nombre ya existe o está fuera del rango de 3 a 50 caracteres | El sistema rechaza el registro. |
| CP-CFG-01-02 | RF-CFG-01 | G2-19 | CA-02 | Unitaria + aceptación | Un teléfono que no tiene 9 o 10 dígitos o no inicia en 0 | Se intenta guardar | El sistema rechaza el registro indicando formato inválido. |
| CP-CFG-01-03 | RF-CFG-01 | G2-19 | CA-03 | Unitaria + aceptación | Una sucursal con citas futuras | Se intenta inactivar | El sistema bloquea la acción mostrando el mensaje de reasignación. |
| CP-CFG-01-04 | RF-CFG-01 | G2-19 | CA-04 | Unitaria + aceptación | Una sucursal con datos válidos | Se guarda | El sistema la registra y queda disponible para consultorios, médicos y búsqueda de disponibilidad. |
| CP-CFG-02-01 | RF-CFG-02 | G2-20 | CA-01 | Unitaria + aceptación | Un código que no cumple la máscara CON-NN o que ya existe en la misma sucursal | Se intenta guardar | El sistema rechaza el registro. |
| CP-CFG-02-02 | RF-CFG-02 | G2-20 | CA-02 | Unitaria + aceptación | Un consultorio con bloques de disponibilidad futuros | Se intenta inactivar | El sistema bloquea la acción mostrando 'El consultorio tiene disponibilidad asignada'. |
| CP-CFG-02-03 | RF-CFG-02 | G2-20 | CA-03 | Unitaria + aceptación | Un código válido y único para una sucursal activa | Se guarda | El sistema registra el consultorio. |
| CP-CFG-03-01 | RF-CFG-03 | G2-21 | CA-01 | Unitaria + aceptación | Un nombre de especialidad duplicado o fuera del rango de 3 a 50 caracteres | Se intenta guardar | El sistema rechaza el registro. |
| CP-CFG-03-02 | RF-CFG-03 | G2-21 | CA-02 | Unitaria + aceptación | Una tarifa menor o igual a 0 o con más de 2 decimales | Se intenta guardar | El sistema rechaza el registro. |
| CP-CFG-03-03 | RF-CFG-03 | G2-21 | CA-03 | Unitaria + aceptación | Una especialidad con citas existentes | El Administrador modifica su tarifa | Las citas existentes conservan el monto original y las nuevas usan la tarifa actualizada. |
| CP-CFG-03-04 | RF-CFG-03 | G2-21 | CA-04 | Unitaria + aceptación | Una especialidad con citas futuras | Se intenta inactivar | El sistema bloquea la acción. |
| CP-CFG-04-01 | RF-CFG-04 | G2-22 | CA-01 | Unitaria + aceptación | El formulario de médico | Falta algún campo obligatorio o no se asigna al menos una especialidad y una sucursal | El sistema rechaza el registro. |
| CP-CFG-04-02 | RF-CFG-04 | G2-22 | CA-02 | Unitaria + aceptación | Una cédula que no supera la validación módulo 10 o ya pertenece a otro médico | Se intenta guardar | El sistema rechaza el registro. |
| CP-CFG-04-03 | RF-CFG-04 | G2-22 | CA-03 | Unitaria + aceptación | Un médico con datos válidos | Se guarda | El sistema lo registra y crea su cuenta con rol Médico. |
| CP-CFG-04-04 | RF-CFG-04 | G2-22 | CA-04 | Unitaria + aceptación | Un médico con citas futuras en una especialidad | Se intenta retirar esa especialidad | El sistema bloquea el cambio mostrando el mensaje de reasignación. |
| CP-CFG-05-01 | RF-CFG-05 | G2-23 | CA-01 | Unitaria + aceptación | Un día marcado como abierto | La hora de inicio es mayor o igual a la hora de fin | El sistema rechaza el cambio. |
| CP-CFG-05-02 | RF-CFG-05 | G2-23 | CA-02 | Unitaria + aceptación | Una excepción en una fecha con citas reservadas | Se intenta guardar | El sistema muestra las citas afectadas y no guarda la excepción. |
| CP-CFG-05-03 | RF-CFG-05 | G2-23 | CA-03 | Unitaria + aceptación | Un horario válido sin citas afectadas | Se guarda | El sistema lo aplica a la búsqueda de disponibilidad y a la validación de bloques de RF-DIS-01. |
| CP-PAC-01-01 | RF-PAC-01 | G2-24 | CA-01 | Unitaria + aceptación | Una cédula que no tiene 10 dígitos o no supera la validación módulo 10 | Se intenta guardar | El sistema rechaza el registro mostrando 'Cédula inválida'. |
| CP-PAC-01-02 | RF-PAC-01 | G2-24 | CA-02 | Unitaria + aceptación | Una cédula ya registrada | Se intenta guardar | El sistema rechaza el registro mostrando 'Paciente ya registrado'. |
| CP-PAC-01-03 | RF-PAC-01 | G2-24 | CA-03 | Integración (Adapter simulado) | Un correo con formato inválido o ya registrado, o un celular que no cumple la máscara 09XXXXXXXX | Se intenta guardar | El sistema rechaza el registro indicando el campo inválido. |
| CP-PAC-01-04 | RF-PAC-01 | G2-24 | CA-04 | Unitaria + aceptación | Un autorregistro de una persona menor de 18 años | Se intenta guardar | El sistema rechaza el registro e indica que debe acercarse a Recepción. |
| CP-PAC-01-05 | RF-PAC-01 | G2-24 | CA-05 | Unitaria + aceptación | Un formulario válido sin el consentimiento aceptado | Se intenta guardar | El sistema no completa el registro. |
| CP-PAC-01-06 | RF-PAC-01 | G2-24 | CA-06 | Integración (Adapter simulado) | Un registro válido realizado por la Recepcionista | Se guarda | El sistema crea al paciente y envía el enlace de activación a su correo. |
| CP-PAC-02-01 | RF-PAC-02 | G2-25 | CA-01 | Unitaria + aceptación | El formulario de registro | Se muestra la casilla de consentimiento | Esta aparece sin marcar. |
| CP-PAC-02-02 | RF-PAC-02 | G2-25 | CA-02 | Unitaria + aceptación | El paciente acepta el consentimiento | Se completa el registro | El sistema guarda fecha, hora, versión del texto y canal. |
| CP-PAC-02-03 | RF-PAC-02 | G2-25 | CA-03 | Unitaria + aceptación | Una nueva versión del texto de tratamiento | El paciente inicia sesión | El sistema le solicita aceptarla antes de continuar. |
| CP-PAC-02-04 | RF-PAC-02 | G2-25 | CA-04 | Unitaria + aceptación | Un paciente con citas futuras | Intenta revocar el consentimiento | El sistema le indica que debe cancelarlas antes de continuar. |
| CP-PAC-02-05 | RF-PAC-02 | G2-25 | CA-05 | Unitaria + aceptación | Un paciente sin citas futuras | Revoca el consentimiento | El sistema inactiva su cuenta e inicia la supresión de sus datos personales. |
| CP-PAC-03-01 | RF-PAC-03 | G2-26 | CA-01 | Unitaria + aceptación | Un paciente existente | Se intenta editar el campo cédula | El sistema no permite su modificación. |
| CP-PAC-03-02 | RF-PAC-03 | G2-26 | CA-02 | Integración (Adapter simulado) | Un paciente que cambia su correo | Guarda | El sistema envía un enlace de confirmación al nuevo correo y mantiene el correo anterior hasta que se confirme. |
| CP-PAC-03-03 | RF-PAC-03 | G2-26 | CA-03 | Unitaria + aceptación | Un usuario con rol Paciente | Intenta modificar sus nombres o su fecha de nacimiento | El sistema no habilita esos campos. |
| CP-PAC-03-04 | RF-PAC-03 | G2-26 | CA-04 | Unitaria + aceptación | Datos válidos | Se guardan | El sistema actualiza al paciente y registra el cambio en la auditoría. |
| CP-PAC-04-01 | RF-PAC-04 | G2-27 | CA-01 | Integración + rendimiento | Una cédula registrada | La Recepcionista busca por cédula | El sistema muestra exactamente ese paciente en un máximo de 3 segundos. |
| CP-PAC-04-02 | RF-PAC-04 | G2-27 | CA-02 | Unitaria + aceptación | Un texto de al menos 3 caracteres | Se busca por nombre | El sistema muestra los pacientes cuyo nombre o apellido lo contiene. |
| CP-PAC-04-03 | RF-PAC-04 | G2-27 | CA-03 | Unitaria + aceptación | Un usuario con rol Médico | Busca un paciente que nunca tuvo cita con él | El sistema no lo muestra en los resultados. |
| CP-PAC-04-04 | RF-PAC-04 | G2-27 | CA-04 | Unitaria + aceptación | Una búsqueda sin resultados realizada por la Recepcionista | Se ejecuta | El sistema muestra 'No se encontraron pacientes' y ofrece registrar uno nuevo. |
| CP-PAC-04-05 | RF-PAC-04 | G2-27 | CA-05 | Integración (Adapter simulado) | Un correo o un celular registrado | Se busca | El sistema muestra solo el paciente con ese dato exacto. |
| CP-PAC-04-06 | RF-PAC-04 | G2-27 | CA-06 | Unitaria + aceptación | Más de 100 resultados | Se muestran | El sistema los pagina de 100 en 100. |
| CP-PAC-05-01 | RF-PAC-05 | G2-28 | CA-01 | Unitaria + aceptación | Un paciente autenticado | Abre 'Mis Citas' | El sistema muestra únicamente sus citas ordenadas por fecha descendente. |
| CP-PAC-05-02 | RF-PAC-05 | G2-28 | CA-02 | Unitaria + aceptación | Una cita próxima que inicia en 4 horas o menos | El paciente la visualiza | El sistema no habilita las opciones Cancelar ni Reprogramar. |
| CP-PAC-05-03 | RF-PAC-05 | G2-28 | CA-03 | Unitaria + aceptación | Un médico que consulta el historial de un paciente suyo | Se muestra | No se incluye ningún dato de pago ni información clínica. |
| CP-PAC-05-04 | RF-PAC-05 | G2-28 | CA-04 | Unitaria + aceptación | El filtro Próximas, Pasadas o Canceladas | Se aplica | El sistema muestra solo las citas de los estados de ese grupo. |
| CP-PAC-05-05 | RF-PAC-05 | G2-28 | CA-05 | Integración (Adapter simulado) | Una cita con pago | El paciente pulsa 'Descargar recibo' | El sistema descarga el recibo REC-AAAA-NNNNNN de RF-PAG-03. |
| CP-CIT-01-01 | RF-CIT-01 | G2-29 | CA-01 | Unitaria + aceptación | Un paciente en la búsqueda | No ha seleccionado sucursal | El sistema no habilita la selección de especialidad. |
| CP-CIT-01-02 | RF-CIT-01 | G2-29 | CA-02 | Integración + rendimiento | Una sucursal, especialidad y tipo de visita seleccionados | Se ejecuta la búsqueda | El sistema muestra en un máximo de 2 segundos solo slots libres dentro del horario global y de los bloques del médico. |
| CP-CIT-01-03 | RF-CIT-01 | G2-29 | CA-03 | Unitaria + aceptación | Un slot con una pre-reserva vigente de otro paciente | Se ejecuta la búsqueda | Ese slot no aparece como disponible. |
| CP-CIT-01-04 | RF-CIT-01 | G2-29 | CA-04 | Unitaria + aceptación | La búsqueda en el portal del paciente | Se muestran los resultados | No aparece ningún slot que inicie en menos de 2 horas. |
| CP-CIT-02-01 | RF-CIT-02 | G2-30 | CA-01 | Unitaria + aceptación | Un paciente autenticado | Selecciona un slot disponible | El sistema lo bloquea durante exactamente 10 minutos y muestra el tiempo restante. |
| CP-CIT-02-02 | RF-CIT-02 | G2-30 | CA-02 | Integración + rendimiento | Dos pacientes que seleccionan el mismo slot simultáneamente | Se procesan las solicitudes | Solo uno obtiene la pre-reserva y el otro recibe 'El horario seleccionado ya no está disponible'. |
| CP-CIT-02-03 | RF-CIT-02 | G2-30 | CA-03 | Integración (Adapter simulado) | Una pre-reserva vigente | El paciente elige 'Pagar en caja' | La cita pasa a PENDIENTE_PAGO y el sistema le notifica que debe confirmar asistencia y pagar antes de la atención. |
| CP-CIT-02-04 | RF-CIT-02 | G2-30 | CA-04 | Unitaria + aceptación | Una pre-reserva sin acción durante 10 minutos | Vence el plazo | El sistema libera el slot y la pre-reserva pasa a EXPIRADA. |
| CP-CIT-02-05 | RF-CIT-02 | G2-30 | CA-05 | Unitaria + aceptación | Un paciente con 2 citas futuras en PENDIENTE_PAGO | Intenta pre-reservar otra con pago en caja | El sistema solo le permite la opción 'Pagar en línea'. |
| CP-CIT-03-01 | RF-CIT-03 | G2-31 | CA-01 | Unitaria + aceptación | Un paciente registrado y un slot disponible | La Recepcionista agenda la cita | El sistema la crea en PENDIENTE_PAGO con la anotación 'Agendada por: Recepcionista \[nombre\]'. |
| CP-CIT-03-02 | RF-CIT-03 | G2-31 | CA-02 | Integración (Adapter simulado) | Una cita agendada por Recepción | Se guarda | El sistema envía al paciente un correo y un SMS con los datos de la cita. |
| CP-CIT-03-03 | RF-CIT-03 | G2-31 | CA-03 | Unitaria + aceptación | Una cita agendada que inicia en menos de 2 horas | Se guarda | El sistema la registra con asistencia confirmada. |
| CP-CIT-03-04 | RF-CIT-03 | G2-31 | CA-04 | Integración + rendimiento | El slot fue tomado por otro usuario segundos antes | La Recepcionista intenta guardar | El sistema rechaza la operación mostrando 'El horario seleccionado ya no está disponible'. |
| CP-CIT-04-01 | RF-CIT-04 | G2-32 | CA-01 | Unitaria + aceptación | Una sucursal sin el indicador 'Atiende walk-in' | La Recepcionista intenta agendar un walk-in | El sistema no habilita la opción. |
| CP-CIT-04-02 | RF-CIT-04 | G2-32 | CA-02 | Unitaria + aceptación | Una fecha distinta al día en curso | Se intenta agendar un walk-in | El sistema rechaza la operación. |
| CP-CIT-04-03 | RF-CIT-04 | G2-32 | CA-03 | Integración (Adapter simulado) | Un paciente registrado y un slot libre hoy | La Recepcionista registra el walk-in y el pago | La cita queda CONFIRMADA y el médico recibe la notificación. |
| CP-CIT-05-01 | RF-CIT-05 | G2-33 | CA-01 | Unitaria + aceptación | Una cita CONFIRMADA que inicia en más de 4 horas | El paciente la cancela indicando un motivo | La cita pasa a CANCELADA y el cupo aparece disponible de inmediato. |
| CP-CIT-05-02 | RF-CIT-05 | G2-33 | CA-02 | Unitaria + aceptación | Una cita que inicia en 4 horas o menos | Se intenta cancelar | El sistema rechaza la acción mostrando 'La cita no puede cancelarse con menos de 4 horas de anticipación'. |
| CP-CIT-05-03 | RF-CIT-05 | G2-33 | CA-03 | Unitaria + aceptación | Una cancelación sin motivo seleccionado | Se intenta confirmar | El sistema rechaza la acción. |
| CP-CIT-05-04 | RF-CIT-05 | G2-33 | CA-04 | Unitaria + aceptación | Una cita pagada que se cancela dentro del plazo | Se confirma la cancelación | El sistema genera una solicitud de reembolso del 100% del pago. |
| CP-CIT-06-01 | RF-CIT-06 | G2-34 | CA-01 | Unitaria + aceptación | Una cita que inicia en más de 4 horas y un nuevo slot libre de la misma especialidad | Se confirma la reprogramación | El sistema asigna el nuevo slot, libera el anterior y conserva el estado y el pago. |
| CP-CIT-06-02 | RF-CIT-06 | G2-34 | CA-02 | Unitaria + aceptación | El nuevo slot fue tomado por otro usuario | Se confirma la reprogramación | El sistema la rechaza y la cita original permanece sin cambios. |
| CP-CIT-06-03 | RF-CIT-06 | G2-34 | CA-03 | Unitaria + aceptación | Una cita reprogramada 2 veces por el paciente | Intenta una tercera reprogramación | El sistema rechaza la acción. |
| CP-CIT-07-01 | RF-CIT-07 | G2-35 | CA-01 | Unitaria + aceptación | Una cita que inicia en menos de 4 horas | La Recepcionista la cancela por el centro indicando el motivo | La cita pasa a CANCELADA_CENTRO. |
| CP-CIT-07-02 | RF-CIT-07 | G2-35 | CA-02 | Unitaria + aceptación | Un médico con varias citas en una fecha | La Recepcionista las cancela en una sola operación | Todas pasan a CANCELADA_CENTRO. |
| CP-CIT-07-03 | RF-CIT-07 | G2-35 | CA-03 | Integración + rendimiento | Una cita pagada cancelada por el centro | Se confirma la acción | El sistema genera la solicitud de reembolso del 100% y notifica al paciente en un máximo de 5 minutos. |
| CP-CIT-08-01 | RF-CIT-08 | G2-36 | CA-01 | Integración (Adapter simulado) | Una cita programada | Faltan 24 horas (±10 minutos) para su inicio | El sistema envía el recordatorio por correo y SMS con el enlace de confirmación. |
| CP-CIT-08-02 | RF-CIT-08 | G2-36 | CA-02 | Unitaria + aceptación | Una cita programada | Faltan 4 horas (±10 minutos) | El sistema envía el segundo recordatorio. |
| CP-CIT-08-03 | RF-CIT-08 | G2-36 | CA-03 | Unitaria + aceptación | El paciente usa el enlace 'Confirmar asistencia' | Lo abre antes del inicio de la cita | El sistema registra la confirmación con fecha y hora. |
| CP-CIT-08-04 | RF-CIT-08 | G2-36 | CA-04 | Integración (Adapter simulado) | Una cita en PENDIENTE_PAGO sin confirmación | Faltan 2 horas para su inicio | El sistema la cancela automáticamente, libera el cupo y notifica al paciente. |
| CP-CIT-08-05 | RF-CIT-08 | G2-36 | CA-05 | Unitaria + aceptación | Una cita CONFIRMADA sin confirmación | Faltan 2 horas para su inicio | El sistema la mantiene y muestra la alerta a la Recepcionista y al médico. |
| CP-PAG-01-01 | RF-PAG-01 | G2-37 | CA-01 | Integración (Adapter simulado) | Una pre-reserva vigente | El paciente paga y la pasarela aprueba la transacción | La cita pasa a CONFIRMADA y el sistema genera el recibo. |
| CP-PAG-01-02 | RF-PAG-01 | G2-37 | CA-02 | Unitaria + aceptación | Un pago rechazado con la pre-reserva aún vigente | Se recibe la respuesta | El sistema muestra el motivo y permite reintentar con otra tarjeta. |
| CP-PAG-01-03 | RF-PAG-01 | G2-37 | CA-03 | Unitaria + aceptación | Un pago rechazado con la pre-reserva expirada | El paciente intenta reintentar | El sistema muestra 'La pre-reserva expiró; seleccione un nuevo horario'. |
| CP-PAG-01-04 | RF-PAG-01 | G2-37 | CA-04 | Unitaria + aceptación | Una cita con un pago aprobado | Se intenta un segundo pago para la misma cita | El sistema lo rechaza. |
| CP-PAG-01-05 | RF-PAG-01 | G2-37 | CA-05 | Unitaria + aceptación | Un pago registrado | Se inspecciona la base de datos | No existe ningún número completo de tarjeta almacenado. |
| CP-PAG-02-01 | RF-PAG-02 | G2-38 | CA-01 | Unitaria + aceptación | Un paciente con citas en PENDIENTE_PAGO | La Recepcionista busca por su cédula | El sistema muestra solo esas citas. |
| CP-PAG-02-02 | RF-PAG-02 | G2-38 | CA-02 | Unitaria + aceptación | Un pago en efectivo con monto recibido menor al monto de la cita | Se intenta registrar | El sistema lo rechaza. |
| CP-PAG-02-03 | RF-PAG-02 | G2-38 | CA-03 | Unitaria + aceptación | Un pago con tarjeta sin número de voucher, o una transferencia sin número de comprobante | Se intenta registrar | El sistema lo rechaza indicando el campo faltante. |
| CP-PAG-02-04 | RF-PAG-02 | G2-38 | CA-04 | Unitaria + aceptación | Un pago válido | Se registra | La cita pasa a CONFIRMADA y deja de aparecer como pendiente de pago. |
| CP-PAG-03-01 | RF-PAG-03 | G2-39 | CA-01 | Integración (Adapter simulado) | Un pago aprobado o registrado | Se confirma | El sistema genera un recibo con un número REC-AAAA-NNNNNN que no se repite. |
| CP-PAG-03-02 | RF-PAG-03 | G2-39 | CA-02 | Integración + rendimiento | Un recibo generado | Se envía | Llega al correo del paciente en un máximo de 5 segundos. |
| CP-PAG-03-03 | RF-PAG-03 | G2-39 | CA-03 | Integración (Adapter simulado) | El código QR de un recibo | Se escanea | Abre la página de verificación con los datos del recibo. |
| CP-PAG-04-01 | RF-PAG-04 | G2-40 | CA-01 | Unitaria + aceptación | Una solicitud de reembolso PENDIENTE | El Administrador la procesa | El sistema registra el reembolso por el 100% del pago original y la marca como REEMBOLSADO. |
| CP-PAG-04-02 | RF-PAG-04 | G2-40 | CA-02 | Unitaria + aceptación | Un pago ya reembolsado | Se intenta reembolsar de nuevo | El sistema rechaza la acción. |
| CP-PAG-04-03 | RF-PAG-04 | G2-40 | CA-03 | Unitaria + aceptación | Una cita en estado AUSENTE o ATENDIDA | Se intenta generar un reembolso | El sistema rechaza la acción. |
| CP-DIS-01-01 | RF-DIS-01 | G2-41 | CA-01 | Unitaria + aceptación | Un bloque fuera del horario global o en una fecha de excepción | Se intenta guardar | El sistema lo rechaza. |
| CP-DIS-01-02 | RF-DIS-01 | G2-41 | CA-02 | Unitaria + aceptación | Un consultorio ocupado por otro médico en el mismo horario | Se intenta guardar el bloque | El sistema lo rechaza mostrando 'El consultorio ya está asignado en ese horario'. |
| CP-DIS-01-03 | RF-DIS-01 | G2-41 | CA-03 | Unitaria + aceptación | Un bloque que se cruza con otro bloque del mismo médico | Se intenta guardar | El sistema lo rechaza. |
| CP-DIS-01-04 | RF-DIS-01 | G2-41 | CA-04 | Integración + rendimiento | Un bloque válido | Se guarda | Sus slots aparecen en la búsqueda de disponibilidad en un máximo de 2 segundos. |
| CP-DIS-02-01 | RF-DIS-02 | G2-42 | CA-01 | Integración + rendimiento | Un bloque sin citas | El médico lo elimina | Sus slots desaparecen de la búsqueda en un máximo de 2 segundos. |
| CP-DIS-02-02 | RF-DIS-02 | G2-42 | CA-02 | Unitaria + aceptación | Un bloque con al menos una cita reservada | El médico intenta eliminarlo o reducirlo | El sistema bloquea la acción mostrando el mensaje de reasignación. |
| CP-DIS-02-03 | RF-DIS-02 | G2-42 | CA-03 | Unitaria + aceptación | Una modificación de disponibilidad | Se guarda | Se registra en la auditoría con los valores anterior y nuevo. |
| CP-DIS-03-01 | RF-DIS-03 | G2-43 | CA-01 | Unitaria + aceptación | Un médico autenticado | Abre su agenda | El sistema muestra solo sus citas del día ordenadas por hora. |
| CP-DIS-03-02 | RF-DIS-03 | G2-43 | CA-02 | Unitaria + aceptación | Una cita sin asistencia confirmada a 2 horas de su inicio | Se muestra la agenda | La cita aparece con la alerta visual. |
| CP-DIS-03-03 | RF-DIS-03 | G2-43 | CA-03 | Unitaria + aceptación | Se agenda una cita nueva para el médico | Tiene la agenda abierta | La cita aparece sin recargar la página. |
| CP-DIS-04-01 | RF-DIS-04 | G2-44 | CA-01 | Unitaria + aceptación | Una cita CONFIRMADA cuya hora de inicio ya llegó | El médico registra la atención | La cita pasa a ATENDIDA. |
| CP-DIS-04-02 | RF-DIS-04 | G2-44 | CA-02 | Unitaria + aceptación | Una cita CONFIRMADA con menos de 15 minutos desde su inicio | El médico intenta marcar ausencia | El sistema no lo permite. |
| CP-DIS-04-03 | RF-DIS-04 | G2-44 | CA-03 | Unitaria + aceptación | Una cita en PENDIENTE_PAGO | El médico intenta marcarla como ATENDIDA | El sistema lo rechaza indicando que el pago está pendiente. |
| CP-DIS-04-04 | RF-DIS-04 | G2-44 | CA-04 | Unitaria + aceptación | Una cita sin registro al cierre de la jornada | Se ejecuta el cierre | El sistema la marca como AUSENTE. |
| CP-DIS-04-05 | RF-DIS-04 | G2-44 | CA-05 | Unitaria + aceptación | Una cita ATENDIDA o AUSENTE registrada hace menos de 24 horas | El médico tratante corrige el registro indicando el motivo | El sistema cambia el estado y deja la corrección en la auditoría; pasadas 24 horas el sistema rechaza la corrección. |
| CP-DIS-05-01 | RF-DIS-05 | G2-45 | CA-01 | Integración (Adapter simulado) | Una cita nueva para el médico | Se registra | El sistema genera la notificación interna y el correo en un máximo de 1 minuto. |
| CP-DIS-05-02 | RF-DIS-05 | G2-45 | CA-02 | Integración (Adapter simulado) | Una cita del médico se cancela o reprograma | Ocurre el evento | El sistema notifica al médico por ambos canales. |
| CP-REP-01-01 | RF-REP-01 | G2-46 | CA-01 | Integración + rendimiento | Filtros combinados de rango de fechas, sucursal, médico y especialidad | Se aplican | El reporte incluye solo los registros que cumplen todos los criterios en un máximo de 3 segundos. |
| CP-REP-01-02 | RF-REP-01 | G2-46 | CA-02 | Integración (consulta) | Un rango con fecha inicio posterior a la fecha fin, o mayor a 12 meses | Se aplica | El sistema rechaza el filtro indicando rango inválido. |
| CP-REP-02-01 | RF-REP-02 | G2-47 | CA-01 | Integración + rendimiento | Un periodo filtrado | Se genera el reporte | Incluye solo citas que alcanzaron CONFIRMADA, con los campos y totales definidos, en un máximo de 5 segundos. |
| CP-REP-02-02 | RF-REP-02 | G2-47 | CA-02 | Integración (consulta) | El reporte generado | Se revisa | Las citas aparecen ordenadas por fecha descendente. |
| CP-REP-03-01 | RF-REP-03 | G2-48 | CA-01 | Integración (consulta) | Un periodo con 8 citas ATENDIDA y 2 AUSENTE para un médico | Se genera el reporte | Muestra 20,00% de ausentismo para ese médico. |
| CP-REP-03-02 | RF-REP-03 | G2-48 | CA-02 | Integración (consulta) | Un periodo filtrado | Se genera el reporte | Muestra la variación respecto al periodo anterior de igual duración. |
| CP-REP-04-01 | RF-REP-04 | G2-49 | CA-01 | Integración (consulta) | Un periodo filtrado | Se genera el reporte | Muestra las cancelaciones agrupadas por motivo y por origen. |
| CP-REP-04-02 | RF-REP-04 | G2-49 | CA-02 | Integración (consulta) | Un paciente con 3 cancelaciones en el periodo | Se genera el reporte | Aparece en la lista de pacientes recurrentes. |
| CP-REP-05-01 | RF-REP-05 | G2-50 | CA-01 | Integración (consulta) | Un periodo con pagos y reembolsos | Se genera el reporte | El ingreso neto es igual al total de pagos aprobados menos el total de reembolsos. |
| CP-REP-05-02 | RF-REP-05 | G2-50 | CA-02 | Integración (consulta) | Un usuario con rol Recepcionista | Intenta acceder al reporte | El sistema rechaza el acceso. |
| CP-REP-06-01 | RF-REP-06 | G2-51 | CA-01 | Integración + rendimiento | Un reporte filtrado | Se exporta en PDF | El archivo se descarga en un máximo de 5 segundos y no permite edición. |
| CP-REP-06-02 | RF-REP-06 | G2-51 | CA-02 | Integración + rendimiento | Un reporte filtrado | Se exporta en Excel (.xlsx) | El archivo se descarga en un máximo de 5 segundos. |
| CP-REP-06-03 | RF-REP-06 | G2-51 | CA-03 | Integración (consulta) | El archivo descargado | Se revisa | Su nombre incluye el tipo de reporte y la fecha de generación, y su contenido indica usuario, fecha y filtros. |

## 7. Casos de prueba no funcionales

| ID | RNF | Tipo | Escenario | Resultado esperado | Herramienta |
|---|---|---|---|---|---|
| CP-RNF-02-01 | RNF-02 | Rendimiento | 50 usuarios concurrentes durante 10 min (k6) | P95 de latencia del servidor < 200 ms; operaciones críticas P99 <= 2,5 s | k6 |
| CP-RNF-04-01 | RNF-04 | Concurrencia | 20 solicitudes simultáneas sobre el mismo slot | Solo una obtiene la reserva; las demás reciben "horario no disponible" en < 200 ms | k6 + JUnit 5 |
| CP-RNF-04-02 | RNF-04 | Concurrencia | 50 transacciones de agendamiento por minuto durante 30 min | Sin interbloqueos ni dobles reservas | k6 + JUnit 5 |
| CP-RNF-06-01 | RNF-06 | Integridad | Forzar un error a mitad del guardado de una cita con pago | Se revierte todo; no quedan registros parciales | JUnit 5 + Testcontainers (PostgreSQL) |
| CP-RNF-06-02 | RNF-06 | Estados | Intentar pasar una cita ATENDIDA a CANCELADA | La transición se rechaza | JUnit 5 |
| CP-RNF-06-03 | RNF-06 | Estados | Ejecutar una transición válida | Queda en la auditoría con origen, fecha y hora | JUnit 5 |
| CP-RNF-01-01 | RNF-01 | Usabilidad | 5 usuarios de 18 a 60 años agendan en el portal a 375 px | 100 % completa en < 3 min y máximo 2 intentos; sin desplazamiento horizontal | Prueba con usuarios + Lighthouse/axe |
| CP-RNF-11-01 | RNF-11 | Seguridad | Inspeccionar la base después de registrar usuarios y pagos | Contraseñas con hash; ningún número completo de tarjeta | Revisión de base de datos |
| CP-RNF-13-01 | RNF-13 | Auditoría | Intentar modificar o eliminar un registro de auditoría | La operación no existe ni se permite | JUnit 5 + Spring Boot Test |

## 8. Pruebas de los patrones de diseño

| Patrón | Caso | Resultado esperado |
|---|---|---|
| Builder | Construir una cita web, una de recepción y una walk-in con `DirectorCita` | Cada una nace en el estado correcto (PRE_RESERVADA, PENDIENTE_PAGO, CONFIRMADA) con sus campos obligatorios |
| Prototype | Clonar un bloque con 8 slots y modificar un slot de la copia | El bloque original no cambia (copia profunda) |
| Prototype | Reprogramar sobre un clon cuyo nuevo slot ya está tomado | Se descarta el clon; la cita original queda igual (RF-CIT-06 CA-02) |
| Adapter | Pagar con `PasarelaPagoAdapter` sobre una pasarela simulada que rechaza | La cita no cambia de estado y se muestra el motivo (RF-PAG-01 CA-02) |
| Adapter | Notificar con `SmsAdapter` un celular 09XXXXXXXX | El proveedor recibe el número en formato +593 |

Los casos de los patrones ya se pueden ejecutar con el modo consola del código de práctica: `java -cp bin Main --cli` en `3. CODIGO/integrado/AgendaMed_Integrado/`.
