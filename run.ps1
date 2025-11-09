# Script para ejecutar el proyecto Java Shop DB
# Este script maneja las dependencias y ejecuta Main.java

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Proyecto Java Shop DB - Ejecutar     " -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar si Maven está instalado
$mavenInstalled = Get-Command mvn -ErrorAction SilentlyContinue

if ($mavenInstalled) {
    Write-Host "✓ Maven encontrado" -ForegroundColor Green
    Write-Host "Compilando y ejecutando con Maven..." -ForegroundColor Yellow
    Write-Host ""
    
    # Compilar el proyecto
    mvn clean compile
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "✓ Compilación exitosa" -ForegroundColor Green
        Write-Host "Iniciando aplicación..." -ForegroundColor Yellow
        Write-Host ""
        
        # Ejecutar el Main
        mvn exec:java -D exec.mainClass="es.fempa.acd.Main"
    } else {
        Write-Host "✗ Error en la compilación" -ForegroundColor Red
    }
} else {
    Write-Host "✗ Maven no está instalado" -ForegroundColor Red
    Write-Host ""
    Write-Host "Opciones para ejecutar el proyecto:" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "1. Instalar Maven:" -ForegroundColor White
    Write-Host "   - Descarga: https://maven.apache.org/download.cgi" -ForegroundColor Gray
    Write-Host "   - O usa: choco install maven (si tienes Chocolatey)" -ForegroundColor Gray
    Write-Host ""
    Write-Host "2. Usar IntelliJ IDEA:" -ForegroundColor White
    Write-Host "   - Abre el proyecto en IntelliJ IDEA" -ForegroundColor Gray
    Write-Host "   - Ejecuta Main.java directamente desde el IDE" -ForegroundColor Gray
    Write-Host ""
    Write-Host "3. Usar Eclipse:" -ForegroundColor White
    Write-Host "   - Importa el proyecto Maven" -ForegroundColor Gray
    Write-Host "   - Run As > Java Application > Main" -ForegroundColor Gray
    Write-Host ""
    
    $response = Read-Host "¿Deseas intentar instalar Maven con Chocolatey? (s/n)"
    
    if ($response -eq "s" -or $response -eq "S") {
        # Verificar si Chocolatey está instalado
        $chocoInstalled = Get-Command choco -ErrorAction SilentlyContinue
        
        if ($chocoInstalled) {
            Write-Host "Instalando Maven..." -ForegroundColor Yellow
            choco install maven -y
            
            if ($LASTEXITCODE -eq 0) {
                Write-Host "✓ Maven instalado exitosamente" -ForegroundColor Green
                Write-Host "Por favor, cierra y vuelve a abrir PowerShell, luego ejecuta este script de nuevo." -ForegroundColor Yellow
            } else {
                Write-Host "✗ Error al instalar Maven" -ForegroundColor Red
            }
        } else {
            Write-Host "Chocolatey no está instalado." -ForegroundColor Red
            Write-Host "Puedes instalarlo desde: https://chocolatey.org/install" -ForegroundColor Yellow
        }
    }
}

Write-Host ""
Write-Host "Presiona Enter para salir..."
Read-Host
