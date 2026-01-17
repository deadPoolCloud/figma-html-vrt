# Figma vs HTML Visual Regression Testing Tool

A comprehensive Java-based tool for comparing Figma UI designs with implemented HTML/CSS web pages at a pixel-to-pixel level.

## 🎯 Objective

This tool helps QA engineers and designers validate that implemented web pages match their Figma designs by providing clear, visual feedback on any discrepancies.

## 🔧 Features

- **Figma Integration**: Fetch design screens from Figma using Figma REST APIs
- **HTML Screen Capture**: Capture full-page screenshots of HTML pages using Selenium WebDriver
- **Pixel-to-Pixel Comparison**: Compare images with configurable thresholds
- **Visual Difference Highlighting**: Red overlay for mismatches, yellow for minor differences
- **Comprehensive Issue Classification**: Alignment, spacing, font, color, and element detection
- **QA-Friendly Reports**: Detailed HTML reports with visual indicators and severity classification

## 🛠️ Tech Stack

- Java 17+
- Selenium WebDriver
- Figma REST API
- OpenCV & Java ImageIO
- TestNG
- Maven
- Feign HTTP Client

## 📁 Project Structure

```
src/
├── main/java/com/weavers/vrt/
│   ├── api/           # Figma API integration
│   ├── image/         # Image comparison logic
│   ├── model/         # Data models
│   ├── report/        # Report generation
│   ├── selenium/      # WebDriver utilities
│   └── util/          # Utility classes
└── test/java/com/weavers/vrt/  # Test classes
```

## 🚀 Getting Started

### Prerequisites

1. Java 17+ installed
2. Maven 3.6+
3. Figma Personal Access Token (for accessing Figma files)

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd figma-html-vrt
   ```

2. Build the project:
   ```bash
   mvn clean install
   ```

### Usage

#### Command Line Interface

```bash
java -cp target/classes:target/dependency/* com.weavers.vrt.VisualRegressionTester \
  <figma_personal_access_token> \
  <figma_file_id> \
  <figma_node_id> \
  <html_url> \
  [output_directory] \
  [viewport_size]
```

**Parameters:**
- `figma_personal_access_token`: Your Figma Personal Access Token
- `figma_file_id`: ID of the Figma file to compare against
- `figma_node_id`: ID of the specific frame/node in the Figma file
- `html_url`: URL of the HTML page to test
- `output_directory`: Directory to save results (default: ./vrt_results)
- `viewport_size`: desktop|tablet|mobile (default: desktop)

**Example:**
```bash
java -cp target/classes:target/dependency/* com.weavers.vrt.VisualRegressionTester \
  abc123def456figmatoken \
  f1234567890 \
  n1234567890 \
  https://example.com/page \
  ./results \
  desktop
```

### Configuration

#### Environment Variables

Set your Figma token as an environment variable:
```bash
export FIGMA_TOKEN=your_figma_token_here
```

## 📊 Output

The tool generates several outputs in the specified output directory:

1. **Figma Image**: Exported from Figma design
2. **HTML Screenshot**: Captured from the live page
3. **Difference Image**: Visual overlay showing mismatches (red) and minor differences (yellow)
4. **HTML Report**: Comprehensive report with visual comparison and issue analysis

### Report Sections

- **Test Summary**: Severity rating and mismatch percentage
- **Side-by-Side Comparison**: Original Figma vs HTML screenshot
- **Difference Visualization**: Highlighted areas where differences occur
- **Issue Analysis**: Detailed breakdown of detected issues
- **Technical Details**: File paths and metadata

### Severity Classification

- **PASS (< 0.5%)**: No significant differences
- **MINOR (0.5-3%)**: Minor visual differences
- **MAJOR (3-10%)**: Noticeable differences affecting UX
- **CRITICAL (> 10%)**: Significant deviations requiring immediate attention

## 🔍 Issue Detection Capabilities

The tool can detect various types of UI discrepancies:

- **Alignment Issues**: Elements not properly aligned
- **Spacing Mismatches**: Padding/margin differences
- **Font Size Discrepancies**: Text size variations
- **Color Mismatches**: Different colors than design
- **Missing Elements**: Elements present in design but missing in implementation
- **Extra Elements**: Elements in implementation but not in design
- **Size Differences**: Dimensional variations

## 🧪 Testing

Run the included tests:
```bash
mvn test
```

## 🚀 Integration with CI/CD

The tool can be integrated into CI/CD pipelines for automated visual regression testing:

```yaml
# Example GitHub Actions workflow
- name: Visual Regression Test
  run: |
    java -cp target/classes:target/dependency/* com.weavers.vrt.VisualRegressionTester \
      ${{ secrets.FIGMA_TOKEN }} \
      ${{ env.FIGMA_FILE_ID }} \
      ${{ env.FIGMA_NODE_ID }} \
      ${{ env.TEST_URL }} \
      ./vrt-reports \
      desktop
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support, please open an issue in the repository or contact the development team.

---

**Note**: This tool requires a valid Figma Personal Access Token to fetch design assets. Ensure you have proper permissions to access the Figma files you want to test against.