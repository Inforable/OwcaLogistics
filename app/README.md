<div align="center">
  <h1>🚚 OWCA Logistics Management System</h1>
  <p><em>A comprehensive logistics management system built with JavaFX and Maven</em></p>
  
  ![Java](https://img.shields.io/badge/Java-17+-orange?style=for-the-badge&logo=java)
  ![JavaFX](https://img.shields.io/badge/JavaFX-19+-blue?style=for-the-badge&logo=java)
  ![Maven](https://img.shields.io/badge/Maven-3.6+-red?style=for-the-badge&logo=apache-maven)
  ![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)
</div>

---

## 📋 Table of Contents

- [✨ Features](#-features)
- [⚡ Quick Start](#-quick-start)
- [🛠️ Installation](#️-installation)
- [🚀 Running the Application](#-running-the-application)
- [🧪 Testing](#-testing)
- [🔧 Plugin Development](#-plugin-development)
- [🐛 Common Problems](#-common-problems)
- [📚 Documentation](#-documentation)

## ✨ Features

<table>
  <tr>
    <td>
      <h3>🔐 Authentication System</h3>
      <ul>
        <li>Secure user login</li>
        <li>Role-based access (Admin/Courier)</li>
        <li>Session management</li>
      </ul>
    </td>
    <td>
      <h3>📦 Shipment Management</h3>
      <ul>
        <li>Domestic & International shipping</li>
        <li>Real-time tracking</li>
        <li>Status updates</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td>
      <h3>👨‍💼 Courier Management</h3>
      <ul>
        <li>Courier profiles</li>
        <li>Task assignment</li>
        <li>Performance tracking</li>
      </ul>
    </td>
    <td>
      <h3>📊 Analytics Dashboard</h3>
      <ul>
        <li>Real-time statistics</li>
        <li>Performance metrics</li>
        <li>Visual reports</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td>
      <h3>🔌 Plugin System</h3>
      <ul>
        <li>Extensible architecture</li>
        <li>Custom plugin development</li>
        <li>Hot-swappable modules</li>
      </ul>
    </td>
    <td>
      <h3>📄 Report Generation</h3>
      <ul>
        <li>PDF reports</li>
        <li>Custom templates</li>
        <li>Automated scheduling</li>
      </ul>
    </td>
  </tr>
</table>

## ⚡ Quick Start

```bash
# Clone the repository
git clone <repository-url>
cd app

# Quick run (after installation)
mvn javafx:run
```

## 🛠️ Installation

### Prerequisites

> **📋 Requirements:**
> - Java Development Kit (JDK) 17 or higher
> - Apache Maven 3.6+
> - JavaFX SDK 19+

### Step-by-Step Installation

#### 1. 📥 Download JavaFX SDK

Navigate to the `app/` directory and download JavaFX SDK:

```bash
curl -L "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip" -o javafx-sdk.zip
```

#### 2. 📂 Extract JavaFX SDK

```bash
unzip javafx-sdk.zip
```

#### 3. 🔧 Set Environment Variables

```bash
export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"
```

> **💡 Tip:** Add this to your `.bashrc` or `.zshrc` for permanent setup

#### 4. 🔨 Build the Application

```bash
mvn clean package
```

## 🚀 Running the Application

### Development Mode

```bash
mvn javafx:run
```

### Production Mode

```bash
java --module-path $PATH_TO_FX \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/courier-app-1.0-SNAPSHOT.jar
```

## 🧪 Testing

Run the complete test suite:

```bash
mvn test -Djava.awt.headless=true \
         -Dtestfx.robot=glass \
         -Dglass.platform=Monocle \
         -Dmonocle.platform=Headless \
         -Dprism.order=sw
```

### Test Coverage

- ✅ Unit Tests
- ✅ Integration Tests
- ✅ Plugin Tests
- ✅ UI Tests (Headless)

## 🔧 Plugin Development

The OWCA Logistics system supports custom plugins for extended functionality:

- 📊 **Analytics Plugins** - Custom data visualization
- 📄 **Report Plugins** - Custom report formats
- 🚗 **Simulator Plugins** - Driver simulation modules

See the [Plugin Development Guide](docs/plugin-development.md) for detailed instructions.

## 🐛 Common Problems

### 🍎 macOS Apple Silicon Issues

For development on macOS Apple Silicon (M1/M2/M3), use ARM64 JavaFX:

<details>
<summary>Click to expand macOS fix</summary>

#### Check System Architecture
```bash
# Verify ARM architecture
uname -m
```

#### Download ARM64 JavaFX SDK
```bash
# Download JavaFX SDK for Apple Silicon
curl -L "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_osx-aarch64_bin-sdk.zip" -o javafx-sdk.zip

# Extract and setup
unzip javafx-sdk.zip
export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"
```

#### Run with Additional Flags
```bash
java --module-path $PATH_TO_FX \
     --add-modules javafx.controls,javafx.fxml \
     -Dprism.order=sw \
     -jar target/courier-app-1.0-SNAPSHOT.jar
```

</details>

### 🐧 Linux Issues

<details>
<summary>Common Linux troubleshooting</summary>

- **Missing JavaFX**: Install OpenJFX package
- **Permission Issues**: Check file permissions
- **Display Issues**: Set `DISPLAY` environment variable

</details>

### 🪟 Windows Issues

<details>
<summary>Windows-specific solutions</summary>

- **Path Separators**: Use `;` instead of `:` in classpath
- **PowerShell**: Use PowerShell for better command support
- **Encoding**: Set UTF-8 encoding for proper character display

</details>

## 📚 Documentation

| Document | Description |
|----------|-------------|
| [API Documentation](docs/api.md) | Complete API reference |
| [Plugin Development](docs/plugin-development.md) | Plugin creation guide |
| [Database Schema](docs/database.md) | Data structure documentation |
| [User Manual](docs/user-manual.md) | End-user documentation |

## 🤝 Contributing

1. 🍴 Fork the repository
2. 🌟 Create a feature branch
3. 💻 Make your changes
4. ✅ Add tests
5. 📝 Update documentation
6. 🚀 Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

<div align="center">
  <p>Made with ❤️ by the ZZZ Team</p>
  <p>
    <a href="#-table-of-contents">Back to Top ⬆️</a>
  </p>
</div>
