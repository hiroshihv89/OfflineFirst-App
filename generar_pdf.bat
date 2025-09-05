@echo off
echo Convirtiendo documentacion a PDF...

REM Verificar si pandoc está instalado
where pandoc >nul 2>nul
if %errorlevel% neq 0 (
    echo Pandoc no está instalado. Instalando...
    winget install pandoc
    if %errorlevel% neq 0 (
        echo Error al instalar pandoc. Por favor instala manualmente desde: https://pandoc.org/installing.html
        pause
        exit /b 1
    )
)

REM Convertir Markdown a PDF
pandoc DOCUMENTACION_PROYECTO.md -o DOCUMENTACION_PROYECTO.pdf --pdf-engine=wkhtmltopdf --css=style.css

if %errorlevel% equ 0 (
    echo PDF generado exitosamente: DOCUMENTACION_PROYECTO.pdf
    echo Abriendo el archivo...
    start DOCUMENTACION_PROYECTO.pdf
) else (
    echo Error al generar PDF. Intentando con método alternativo...
    pandoc DOCUMENTACION_PROYECTO.md -o DOCUMENTACION_PROYECTO.pdf
    if %errorlevel% equ 0 (
        echo PDF generado exitosamente: DOCUMENTACION_PROYECTO.pdf
        start DOCUMENTACION_PROYECTO.pdf
    ) else (
        echo No se pudo generar PDF. El archivo Markdown está listo para convertir manualmente.
    )
)

pause

