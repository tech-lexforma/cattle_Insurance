import fs from 'node:fs/promises';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

const workspaceDir = '/Users/aakash/AndroidStudioProjects/CattleInsurance';
const skillDir = '/Users/aakash/.codex/plugins/cache/openai-primary-runtime/presentations/26.1208.11412/skills/presentations';
const runtimePython = '/Users/aakash/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/bin/python3';
const candidatePath = path.join(workspaceDir, '.presentation-build', 'cattle-insurance-workflow-draft.pptx');
const finalPath = path.join(workspaceDir, 'output', 'Cattle_Insurance_Workflow_and_Comparison.pptx');
const { finalizePresentation } = await import(pathToFileURL(path.join(skillDir, 'container_tools', 'artifact_tool_utils.mjs')).href);
await fs.mkdir(path.dirname(finalPath), { recursive: true });
const result = await finalizePresentation({
  workspaceDir,
  candidatePath,
  finalPath,
  pythonExecutable: runtimePython,
  integrityValidatorPath: path.join(skillDir, 'container_tools', 'inspect_presentation_package_integrity.py'),
  layoutValidatorPath: path.join(skillDir, 'container_tools', 'inspect_presentation_layout_geometry.py'),
  layoutArgs: ['--expected-slide-size-emu', '12192000,6858000', '--cover-role', 'cover'],
  explicitTotalSlideCount: 6,
  requiredNativeTableOwnerSlides: [],
  requiredNativeChartOwnerSlides: [],
  fontPolicy: { basis: 'design', families: ['Arial'] },
  verifyArtifactToolImport: true,
  receiptPath: path.join(workspaceDir, '.presentation-build', 'validation.json'),
});
console.log(JSON.stringify(result));
