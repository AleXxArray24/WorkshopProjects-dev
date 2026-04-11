# 💰 Finance Personal Java

¡Bienvenido a **Finance Personal**! Una solución integral diseñada para ayudarte a tomar el control total de tu vida financiera. Esta aplicación permite a los usuarios organizar sus presupuestos, monitorear gastos en tiempo real y visualizar su progreso hacia metas de ahorro mediante una interfaz intuitiva y moderna.

---

## Características Principales

Nuestra aplicación está diseñada bajo el concepto de "Simplicidad y Control". Las funciones clave incluyen:

* **Gestión de Cuentas:** Administra múltiples cuentas bancarias o efectivo desde un solo lugar.
* **Seguimiento de Ingresos y Gastos:** Registro detallado de cada movimiento financiero.
* **Gráficos Interactivos:** Visualización dinámica de tus hábitos de consumo.
* **Historial de Transacciones:** Consulta completa de movimientos pasados para un orden impecable.
* **Visualización Resumida:** Un tablero (Dashboard) principal con el estado actual de tus finanzas.
* **Objetivos de Ahorro:** Define metas y haz seguimiento de cuánto te falta para lograrlas.

---

## Vista Previa del Software

A continuación, se muestran los módulos principales de la aplicación:

### Acceso y Registro
Para garantizar la seguridad de tus datos, contamos con un sistema de autenticación sólido.

| Inicio de Sesión | Registro de Usuario |
| :---: | :---: |
| ![Login](./Image/INICIO_DE_SESION.png) | ![Registro](./Image/REGISTRO.png) |

---

### Gestión y Monitoreo
Controla cada centavo con nuestras herramientas de seguimiento.

#### Pantalla Principal (Dashboard)
![Inicio](./Image/INICIO.png)

#### Módulos Detallados
* **Gestión de Cuentas:**
    ![Cuentas](./Image/CUENTAS.png)
* **Control de Gastos e Ingresos:**
    ![Gastos](./Image/GASTOS.png) ![Ingresos](./Image/INGRESOS.png)
* **Presupuestos Definidos:**
    ![Presupuestos](./Image/PRESUPUESTOS.png)

---

## Tecnologías Utilizadas

* **Entorno:** ApacheNetbeans 29 + JDK 25
* **Lenguaje:** Java
* **Base de Datos:** MySQL (Carpeta `./DataBase`)
* **Librerías:** Ubicadas en la carpeta `./LIB` (incluye drivers de conexión y librerías gráficas).

---

## 📂 Estructura del Proyecto

```text
Finance_Personal_java/
├── DataBase/          # Archivos de base de datos y scripts SQL
├── FinancePersonal/    # Código fuente del aplicativo
├── Image/             # Recursos visuales y capturas de pantalla
└── LIB/               # Librerías externas (.jar)