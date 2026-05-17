const { execSync } = require("node:child_process");

const allowedTypes = [
  "feat",
  "fix",
  "docs",
  "style",
  "refactor",
  "perf",
  "test",
  "build",
  "ci",
  "chore",
  "revert",
];

const branch = execSync("git branch --show-current", { encoding: "utf8" }).trim();
const protectedBranches = ["main", "master", "develop"];
const pattern = new RegExp(`^(${allowedTypes.join("|")})[/-][a-z0-9][a-z0-9._-]*$`);

if (protectedBranches.includes(branch)) {
  process.exit(0);
}

if (!pattern.test(branch)) {
  console.error(`Invalid branch name: ${branch}`);
  console.error(`Use: <type>/<short-description> or <type>-<short-description>`);
  console.error(`Allowed types: ${allowedTypes.join(", ")}`);
  process.exit(1);
}

console.log(`Branch name OK: ${branch}`);
