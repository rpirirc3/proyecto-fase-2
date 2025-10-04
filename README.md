# Proyecto Atletas — Fase 2 (r11)

Corre por defecto en **CSV** (no necesitas BD).

## Cómo correr en IntelliJ
1) Abre el proyecto (pom.xml).  
2) SDK 17 + Language level 17 (File ▸ Project Structure).  
3) Run config → Application → **Main class:** `com.atletas.app.Main` → JRE 17 → Working dir `$ProjectFileDir$`.  
4) Run ▶️.

Opciones de menú: atletas, entrenamientos, estadísticas, comparación nacional vs internacional, planilla mensual, export CSV y JSON, import JSON.

Para BD (después): cambia `storage.mode` a `jdbc` y agrega repositorios JDBC (no incluidos en esta versión mínima). 
