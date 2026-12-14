// Applies the Safari 27.2 blank-screen workaround to Skiko's glue code (skiko.mjs).
// See composeApp/webpack/skikoNoTailCall.cjs for the details.
// (The Kotlin Gradle plugin merges files in webpack.config.d into its webpack config;
//  the `config` object below is webpack's configuration.)
;(function () {
    const path = require("path");
    const fs = require("fs");

    // This file runs from inside the build folder; walk up to the project root to find the loader.
    let dir = __dirname;
    while (!fs.existsSync(path.join(dir, "settings.gradle.kts"))) {
        const parent = path.dirname(dir);
        if (parent === dir) {
            throw new Error("skikoNoTailCall: could not find the project root (settings.gradle.kts)");
        }
        dir = parent;
    }
    const loader = path.join(dir, "composeApp", "webpack", "skikoNoTailCall.cjs");

    config.module = config.module || {};
    config.module.rules = config.module.rules || [];
    config.module.rules.push({
        test: /[\\/]skiko\.mjs$/,
        use: [{ loader: loader }]
    });
})();
