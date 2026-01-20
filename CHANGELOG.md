# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial release of Qwerty Learner for IntelliJ IDEA
- Core typing practice engine with real-time validation
- Multiple dictionary support (CET-4, CET-6, TOEFL, etc.)
- Chapter system with navigation
- Editor sticky line for word display
- Keyboard sound effects
- Settings panel with configuration options
- Toggle, change dictionary, and change chapter actions
- User preferences persistence

## [1.0.0] - 2026-01-20

### Added
- Initial release
- Basic typing practice functionality
- CET-4 and CET-6 dictionaries
- Word visibility toggle (dictation mode)
- Keyboard shortcut support (Ctrl+Shift+Q / Shift+Alt+Q)
- Error highlighting with configurable color
- Chapter cycle mode
- Random word order mode
- Tool window for status display
- Sound effects for typing feedback
- Configuration persistence

### Technical Details
- Kotlin 1.8 with Gradle 8.5
- IntelliJ Platform SDK 2023.1.5
- JUnit 5 and MockK for testing
- Kotlinx Serialization for JSON handling
- Compatible with IntelliJ IDEA 2023.1+

[Unreleased]: https://github.com/yourusername/qwerty-learner-idea/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/yourusername/qwerty-learner-idea/releases/tag/v1.0.0
