// Workaround for a Safari 27.2 bug that leaves Compose web apps blank (white screen).
//
// WebKit bug 329421 (JetBrains issue CMP-10986): when JavaScript calls a WebAssembly export in
// "tail position" (as the last thing a function does), Safari 27.2 passes 0/1-valued float
// arguments as NaN. Skiko's glue code (skiko.mjs) calls every Skia function that way:
//     (...a) => (name = loadedWasm._["name"])(...a)
// so Skia receives NaN sizes and draws nothing.
//
// This webpack loader rewrites each of those wrappers so the call is inside a try block,
// which is not a tail position:
//     (...a) => { try { return (name = loadedWasm._["name"])(...a); } catch (e) { throw e; } }
// Behaviour is identical everywhere; it only avoids the Safari bug.
//
// Remove this (and webpack.config.d/skikoNoTailCall.js) once Safari versions with the WebKit
// fix are common.

const WRAPPER = /\(\.\.\.a\) => \(([A-Za-z0-9_$]+) = loadedWasm\._\["\1"\]\)\(\.\.\.a\)/g;

function rewrite(source) {
    let count = 0;
    const output = source.replace(WRAPPER, (match, name) => {
        count++;
        return `(...a) => { try { return (${name} = loadedWasm._["${name}"])(...a); } catch (e) { throw e; } }`;
    });
    return { output, count };
}

module.exports = function skikoNoTailCall(source) {
    const { output, count } = rewrite(source);
    if (count === 0) {
        // Fail loudly: a new Skiko version may have changed its glue code, and silently
        // shipping without the workaround would bring back the blank screen on Safari 27.2.
        throw new Error(
            "skikoNoTailCall: no Skiko export wrappers matched in skiko.mjs, so the Safari 27.2 " +
            "workaround did not apply. Check the skiko.mjs format and update the pattern."
        );
    }
    return output;
};

module.exports.rewrite = rewrite;
