FocusFlip — Modo "No Molestar" por Inclinación y Sensores

20253ds008
20253ds021
20253ds030
20253ds007

FocusFlip es una aplicación móvil Android enfocada en reducir distracciones durante las sesiones de estudio.

Al colocar el teléfono boca abajo sobre el escritorio, los sensores de hardware (acelerómetro, proximidad y luz ambiental) activan automáticamente el Modo Enfoque, reproducen un sonido de inicio y arrancan el cronómetro de estudio. Al levantar el teléfono, la sesión se pausa automáticamente con una alerta sonora.

Principales funcionalidades:

Registro e inicio de sesión de estudiantes.
Selección y creación de asignaturas personalizadas.
Seguimiento de horas enfocadas, racha de días y meta diaria editable.
Bitácora de sesiones (CRUD): guardar sesiones medidas con notas, consultar historial, editar notas y eliminar registros.
Arquitectura MVVM.

POST	/api/auth/register	Registra un nuevo estudiante (matricula, nombre_completo, correo, password).
POST	/api/auth/login	Inicia sesión validando correo o matrícula y contraseña (correo, password).
GET	/api/sessions?user_matricula={matricula}	Consulta el historial de sesiones de estudio del estudiante.
POST	/api/sessions	Registra una nueva sesión enfocada (user_matricula, asignatura, duracion_minutos, notas, fecha, promedio_lux, sensor_modo).
PUT	/api/sessions/{id}	Actualiza las notas de una sesión existente.
DELETE	/api/sessions/{id}	Elimina una sesión por su ID.
PUT	/api/goals	Actualiza la meta diaria de minutos (user_matricula, daily_goal_minutes).



