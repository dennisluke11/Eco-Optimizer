# Publishing Guide - Eco-Optimizer SDK

This guide will help you publish the Eco-Optimizer SDK to a public repository so developers can use it in their projects.

---

## 🎯 Recommended: JitPack (Easiest)

**JitPack** is the easiest way to publish your SDK. It automatically builds from GitHub and makes it available via Maven.

### ✅ Advantages
- ✅ **Zero configuration** - Just push to GitHub
- ✅ **Automatic builds** - Builds on every release/tag
- ✅ **Free** - No cost
- ✅ **Fast setup** - Works in minutes

### 📋 Setup Steps

#### Step 1: Create GitHub Repository

1. Go to [GitHub](https://github.com) and create a new repository
2. Name it: `Eco-Optimizer` (or your preferred name)
3. Make it **public** (required for JitPack)
4. **Don't** initialize with README (we already have one)

#### Step 2: Update Configuration

The `eco-optimizer-sdk/build.gradle.kts` is already configured with:

```kotlin
groupId = "com.github.dennisluke11"
artifactId = "Eco-Optimizer"
```

**Your configuration is ready!** No changes needed.

#### Step 3: Update jitpack.yml

The `jitpack.yml` file is already created. It's configured correctly.

#### Step 4: Push to GitHub

```bash
# Initialize git (if not already done)
git init

# Add all files
git add .

# Commit
git commit -m "Initial release: Eco-Optimizer SDK v1.0.0"

# Add remote (your GitHub URL)
git remote add origin https://github.com/dennisluke11/Eco-Optimizer.git

# Push to GitHub
git branch -M main
git push -u origin main
```

#### Step 5: Create Release Tag

```bash
# Create and push a tag
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

#### Step 6: Verify on JitPack

1. Go to [JitPack.io](https://jitpack.io)
2. Enter your repository URL: `https://github.com/dennisluke11/Eco-Optimizer`
3. Click "Look up"
4. JitPack will build your SDK automatically
5. Wait for build to complete (usually 2-5 minutes)

#### Step 7: Use in Projects

Once built, developers can use it:

**In `settings.gradle.kts`:**
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }  // Add JitPack
    }
}
```

**In `build.gradle.kts`:**
```kotlin
dependencies {
    implementation("com.github.dennisluke11:Eco-Optimizer:1.0.0")
}
```

---

## 🏢 Alternative: Maven Central (More Official)

**Maven Central** is the official repository for Java/Android libraries. It's more complex but more official.

### ✅ Advantages
- ✅ **Official** - Industry standard
- ✅ **Widely trusted** - Used by major libraries
- ✅ **No repository URL needed** - Already in Maven Central

### ⚠️ Disadvantages
- ⚠️ **Complex setup** - Requires GPG keys, Sonatype account
- ⚠️ **Review process** - Takes 1-2 days for approval
- ⚠️ **More maintenance** - Need to maintain credentials

### 📋 Setup Steps

#### Step 1: Create Sonatype Account

1. Go to [Sonatype JIRA](https://issues.sonatype.org)
2. Create an account
3. Create a new ticket to request a groupId
4. Wait for approval (usually 1-2 days)

#### Step 2: Generate GPG Keys

```bash
# Generate GPG key
gpg --gen-key

# List keys
gpg --list-keys

# Export public key
gpg --keyserver keyserver.ubuntu.com --send-keys YOUR_KEY_ID
```

#### Step 3: Update build.gradle.kts

Add signing configuration:

```kotlin
plugins {
    id("signing")
}

signing {
    useGpgCmd()
    sign(publishing.publications["release"])
}
```

#### Step 4: Configure Credentials

Add to `gradle.properties`:
```properties
sonatypeUsername=your-username
sonatypePassword=your-password
signing.keyId=YOUR_KEY_ID
signing.password=YOUR_KEY_PASSWORD
signing.secretKeyRingFile=/path/to/.gnupg/secring.gpg
```

#### Step 5: Update Publishing Configuration

```kotlin
publishing {
    repositories {
        maven {
            name = "sonatype"
            url = uri("https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/")
            credentials {
                username = project.findProperty("sonatypeUsername") as String?
                password = project.findProperty("sonatypePassword") as String?
            }
        }
    }
}
```

#### Step 6: Publish

```bash
./gradlew publishReleasePublicationToSonatypeRepository
```

---

## 📦 Alternative: GitHub Packages

**GitHub Packages** is good if you want to keep everything on GitHub.

### ✅ Advantages
- ✅ **Integrated with GitHub** - Everything in one place
- ✅ **Free for public repos** - No cost
- ✅ **Easy setup** - Uses GitHub credentials

### ⚠️ Disadvantages
- ⚠️ **Requires authentication** - Users need GitHub token
- ⚠️ **Less discoverable** - Not as widely used

### 📋 Setup Steps

#### Step 1: Update build.gradle.kts

```kotlin
publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/dennisluke11/Eco-Optimizer")
            credentials {
                username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_ACTOR")
                password = project.findProperty("gpr.token") as String? ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
```

#### Step 2: Create GitHub Token

1. Go to GitHub Settings → Developer settings → Personal access tokens
2. Create token with `write:packages` permission
3. Add to `gradle.properties`:
```properties
gpr.user=dennisluke11
gpr.token=your-token-here
```

#### Step 3: Publish

```bash
./gradlew publishReleasePublicationToGitHubPackagesRepository
```

---

## 🎯 Recommendation: Start with JitPack

**For your first release, use JitPack because:**

1. ✅ **Easiest** - Just push to GitHub
2. ✅ **Fastest** - Works in minutes
3. ✅ **No credentials** - No setup needed
4. ✅ **Free** - No cost
5. ✅ **Good enough** - Works for most use cases

**You can always migrate to Maven Central later** if you need more official distribution.

---

## 📝 Pre-Publishing Checklist

Before publishing, make sure:

- [ ] Update `groupId` in `build.gradle.kts` with your GitHub username
- [ ] Update `artifactId` if needed (default: "Eco-Optimizer")
- [ ] Update version in `SDKVersion.kt`
- [ ] Update README.md with correct repository URL
- [ ] Add LICENSE file (Apache-2.0 recommended)
- [ ] Test the build: `./gradlew :eco-optimizer-sdk:build`
- [ ] Create a release tag: `git tag v1.0.0`
- [ ] Push to GitHub

---

## 🚀 Quick Start (JitPack)

**Fastest way to publish:**

1. **Verify groupId (already configured):**
   ```kotlin
   // In eco-optimizer-sdk/build.gradle.kts
   groupId = "com.github.dennisluke11"  // ✅ Already configured
   ```

2. **Push to GitHub:**
   ```bash
   git init
   git add .
   git commit -m "Initial release"
   git remote add origin https://github.com/dennisluke11/Eco-Optimizer.git
   git push -u origin main
   git tag v1.0.0
   git push origin v1.0.0
   ```

3. **Verify on JitPack:**
   - Go to https://jitpack.io
   - Enter your repo URL
   - Wait for build

4. **Use in projects:**
   ```kotlin
   // settings.gradle.kts
   maven { url = uri("https://jitpack.io") }
   
   // build.gradle.kts
   implementation("com.github.dennisluke11:Eco-Optimizer:1.0.0")
   ```

---

## 📚 Additional Resources

- [JitPack Documentation](https://jitpack.io/docs/)
- [Maven Central Guide](https://central.sonatype.org/publish/publish-guide/)
- [GitHub Packages Guide](https://docs.github.com/en/packages)

---

## ✅ After Publishing

Once published, update your README.md:

```markdown
## 📦 Installation

Add to your `settings.gradle.kts`:
```kotlin
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

Add to your `build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.github.dennisluke11:Eco-Optimizer:1.0.0")
}
```
```

---

**Ready to publish?** Follow the JitPack steps above - it's the fastest way to get your SDK public! 🚀
