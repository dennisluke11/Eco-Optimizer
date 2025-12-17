# Quick Publish Guide - 5 Steps to Public SDK

## 🚀 Fastest Way: JitPack (Recommended)

### Step 1: Verify Configuration

The `eco-optimizer-sdk/build.gradle.kts` is already configured:

```kotlin
groupId = "com.github.dennisluke11"
artifactId = "Eco-Optimizer"
```

**✅ Your configuration is ready!** No changes needed.

### Step 2: Create GitHub Repository

1. Go to [GitHub.com](https://github.com)
2. Click "New repository"
3. Name: `Eco-Optimizer` (or your preferred name)
4. Make it **Public** (required for JitPack)
5. **Don't** initialize with README
6. Click "Create repository"

### Step 3: Push to GitHub

```bash
# Navigate to project directory
cd /Users/dennislukeowuor/Desktop/Eco-Optimizer

# Initialize git (if not already done)
git init

# Add all files
git add .

# Commit
git commit -m "Initial release: Eco-Optimizer SDK v1.0.0"

# Add remote
git remote add origin https://github.com/dennisluke11/Eco-Optimizer.git

# Push to GitHub
git branch -M main
git push -u origin main
```

### Step 4: Create Release Tag

```bash
# Create version tag
git tag -a v1.0.0 -m "Release version 1.0.0"

# Push tag to GitHub
git push origin v1.0.0
```

### Step 5: Verify on JitPack

1. Go to [https://jitpack.io](https://jitpack.io)
2. Enter your repository URL: `https://github.com/dennisluke11/Eco-Optimizer`
3. Click "Look up"
4. Wait 2-5 minutes for build to complete
5. Once green ✅, your SDK is live!

---

## 📦 Using Your Published SDK

Once JitPack builds successfully, developers can use it:

**In `settings.gradle.kts`:**
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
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

## ✅ That's It!

Your SDK is now public and can be used by anyone! 🎉

For detailed information, see [PUBLISHING_GUIDE.md](PUBLISHING_GUIDE.md)

