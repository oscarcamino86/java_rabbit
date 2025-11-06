mvn clean install

mvn spring-boot:run

http://localhost:8000/api/users
http://localhost:9100/api/students

docker-compose up --build

docker-compose up -d

http://localhost:9100/health
http://localhost:9100/test


http://localhost:15672
Usuario: guest
Contraseña: guest

# Comandos para PowerShell (Windows)

## Crear usuarios usando PowerShell (Opción 1 - Recomendada)
$body = @{name="Juan Perez"; email="jfarfan@tecsup.edu.pe"; phone="123456789"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/users" -Method POST -Body $body -ContentType "application/json"

$body = @{name="Juan Perez"; email="jfarfan@example.com"; phone="123456789"} | ConvertTo-Json  
Invoke-RestMethod -Uri "http://localhost:9100/api/users" -Method POST -Body $body -ContentType "application/json"

## Crear usuarios usando curl.exe (Opción 2)
curl.exe -X POST http://localhost:9100/api/users -H "Content-Type: application/json" -d "{\"name\":\"Juan Perez\",\"email\":\"jfarfan@tecsup.edu.pe\",\"phone\":\"123456789\"}"

curl.exe -X POST http://localhost:9100/api/users -H "Content-Type: application/json" -d "{\"name\":\"Juan Perez\",\"email\":\"jfarfan@example.com\",\"phone\":\"123456789\"}"

## Obtener todos los usuarios
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/users" -Method GET
# curl.exe:
curl.exe -X GET http://localhost:9100/api/users

## Obtener un usuario específico
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/users/1" -Method GET
# curl.exe:
curl.exe -X GET http://localhost:9100/api/users/1


## Pruebas (PowerShell)

# Test endpoint
curl.exe -X GET http://localhost:9100/test

# Crear usuarios de prueba
$body1 = @{name="Juan Perez"; email="juan@example.com"; phone="123456789"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/users" -Method POST -Body $body1 -ContentType "application/json"

$body2 = @{name="Ana Torres"; email="ana@example.com"; phone="123456789"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/users" -Method POST -Body $body2 -ContentType "application/json"

# Ver todos los usuarios
Invoke-RestMethod -Uri "http://localhost:9100/api/users" -Method GET

## Pruebas (curl.exe - alternativa)
curl.exe -X GET http://localhost:9100/test
curl.exe -X POST http://localhost:9100/api/users -H "Content-Type: application/json" -d "{\"name\":\"Juan Perez\",\"email\":\"juan@example.com\",\"phone\":\"123456789\"}"
curl.exe -X POST http://localhost:9100/api/users -H "Content-Type: application/json" -d "{\"name\":\"Ana Torres\",\"email\":\"ana@example.com\",\"phone\":\"123456789\"}"
curl.exe -X GET http://localhost:9100/api/users

# ================================
# API DE ESTUDIANTES
# ================================

## Crear estudiantes usando PowerShell (Opción 1 - Recomendada)
$student1 = @{
    nombre="Juan Carlos"
    apellido="Pérez García"
    dni="12345678"
    email="juan.perez@estudiante.com"
    telefono="987654321"
    fechaNacimiento="2000-05-15"
    direccion="Av. Principal 123, Lima"
} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/students" -Method POST -Body $student1 -ContentType "application/json"

$student2 = @{
    nombre="María Elena"
    apellido="González Torres"
    dni="87654321"
    email="maria.gonzalez@estudiante.com"
    telefono="912345678"
    fechaNacimiento="1999-11-20"
    direccion="Jr. Los Olivos 456, Arequipa"
} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/students" -Method POST -Body $student2 -ContentType "application/json"

## Crear estudiantes usando curl.exe (Opción 2)
curl.exe -X POST http://localhost:9100/api/students -H "Content-Type: application/json" -d "{\"nombre\":\"Pedro Luis\",\"apellido\":\"Rodríguez Silva\",\"dni\":\"11223344\",\"email\":\"pedro.rodriguez@estudiante.com\",\"telefono\":\"955667788\",\"fechaNacimiento\":\"2001-03-10\",\"direccion\":\"Calle Las Flores 789, Cusco\"}"

curl.exe -X POST http://localhost:9100/api/students -H "Content-Type: application/json" -d "{\"nombre\":\"Ana Sofía\",\"apellido\":\"Martínez López\",\"dni\":\"44332211\",\"email\":\"ana.martinez@estudiante.com\",\"telefono\":\"966778899\",\"fechaNacimiento\":\"2000-08-25\",\"direccion\":\"Av. Universitaria 321, Trujillo\"}"

## Obtener todos los estudiantes
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students" -Method GET
# curl.exe:
curl.exe -X GET http://localhost:9100/api/students

## Obtener solo estudiantes activos
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students?activeOnly=true" -Method GET
# curl.exe:
curl.exe -X GET "http://localhost:9100/api/students?activeOnly=true"

## Obtener un estudiante específico por ID
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/1" -Method GET
# curl.exe:
curl.exe -X GET http://localhost:9100/api/students/1

## Buscar estudiante por DNI
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/dni/12345678" -Method GET
# curl.exe:
curl.exe -X GET http://localhost:9100/api/students/dni/12345678

## Buscar estudiante por email
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/email?email=juan.perez@estudiante.com" -Method GET
# curl.exe:
curl.exe -X GET "http://localhost:9100/api/students/email?email=juan.perez@estudiante.com"

## Buscar estudiantes por apellido
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/search/apellido?apellido=Pérez" -Method GET
# curl.exe:
curl.exe -X GET "http://localhost:9100/api/students/search/apellido?apellido=Pérez"

## Buscar estudiantes por nombre completo
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/search/nombre?nombre=Juan" -Method GET
# curl.exe:
curl.exe -X GET "http://localhost:9100/api/students/search/nombre?nombre=Juan"

## Actualizar un estudiante
$updatedStudent = @{
    nombre="Juan Carlos"
    apellido="Pérez Actualizado"
    dni="12345678"
    email="juan.actualizado@estudiante.com"
    telefono="999888777"
    fechaNacimiento="2000-05-15"
    direccion="Nueva dirección 999"
} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/students/1" -Method PUT -Body $updatedStudent -ContentType "application/json"

## Desactivar un estudiante
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/1/deactivate" -Method PATCH
# curl.exe:
curl.exe -X PATCH http://localhost:9100/api/students/1/deactivate

## Reactivar un estudiante
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/1/activate" -Method PATCH
# curl.exe:
curl.exe -X PATCH http://localhost:9100/api/students/1/activate

## Obtener estadísticas de estudiantes
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/stats" -Method GET
# curl.exe:
curl.exe -X GET http://localhost:9100/api/students/stats

## Eliminar un estudiante (definitivo)
# PowerShell:
Invoke-RestMethod -Uri "http://localhost:9100/api/students/2" -Method DELETE
# curl.exe:
curl.exe -X DELETE http://localhost:9100/api/students/2

## Pruebas completas de estudiantes (PowerShell)

# Test endpoint general
curl.exe -X GET http://localhost:9100/test

# Crear varios estudiantes de prueba
$student1 = @{nombre="Carlos"; apellido="Mendoza"; dni="10101010"; email="carlos@test.com"; telefono="987654321"; fechaNacimiento="2000-01-15"; direccion="Lima 123"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/students" -Method POST -Body $student1 -ContentType "application/json"

$student2 = @{nombre="Lucía"; apellido="Fernández"; dni="20202020"; email="lucia@test.com"; telefono="912345678"; fechaNacimiento="1999-07-22"; direccion="Arequipa 456"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/students" -Method POST -Body $student2 -ContentType "application/json"

$student3 = @{nombre="Roberto"; apellido="Silva"; dni="30303030"; email="roberto@test.com"; telefono="955667788"; fechaNacimiento="2001-12-05"; direccion="Cusco 789"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:9100/api/students" -Method POST -Body $student3 -ContentType "application/json"

# Ver todos los estudiantes
Invoke-RestMethod -Uri "http://localhost:9100/api/students" -Method GET

# Ver estadísticas
Invoke-RestMethod -Uri "http://localhost:9100/api/students/stats" -Method GET

