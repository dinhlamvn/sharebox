const concepts = {
  index: { name: 'Quick Create', headline: 'Create a box', description: 'Give your files, photos, and notes a place to live.' },
  preview: { name: 'Live Preview', headline: 'Make it yours', description: 'See how your new box will look in the gallery.' },
  guided: { name: 'Guided Setup', headline: 'Name your box', description: 'Start with a name you’ll recognize in your library.' },
  privacy: { name: 'Privacy First', headline: 'Create a box', description: 'Decide how this box opens, then give it a name.' },
  sheet: { name: 'Create Sheet', headline: 'New box', description: 'Keep everything for one project or idea together.' },
};
const view = document.body.dataset.concept;
const concept = concepts[view];
const icons = {
  folder: '<path d="M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>',
  lock: '<rect x="5" y="10" width="14" height="10" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/>',
  open: '<rect x="5" y="10" width="14" height="10" rx="2"/><path d="M8 10V7a4 4 0 0 1 7-2"/>',
  back: '<path d="M20 12H4m7-7-7 7 7 7"/>',
  check: '<path d="m5 12 5 5 9-9"/>',
  arrow: '<path d="M4 12h15m-7-7 7 7-7 7"/>',
  close: '<path d="m6 6 12 12M18 6 6 18"/>',
};
const icon = name => `<svg aria-hidden="true" viewBox="0 0 24 24">${icons[name]}</svg>`;
const fields = `
  <div class="field-stack">
    <label for="name">Box name</label>
    <input id="name" name="name" placeholder="e.g. Weekend plans" required>
    <label for="description">Description <span>Optional</span></label>
    <textarea id="description" name="description" rows="3" placeholder="What will you keep here?"></textarea>
  </div>`;
const choices = view === 'privacy' ? `
  <fieldset class="choices"><legend>Box access</legend>
    <label class="choice"><input type="radio" name="access" value="open" checked>
      <span class="choice-icon">${icon('open')}</span><span><strong>Open in ShareBox</strong><small>Access from your library without a passcode.</small></span></label>
    <label class="choice"><input type="radio" name="access" value="locked">
      <span class="choice-icon">${icon('lock')}</span><span><strong>Require a passcode</strong><small>Enter six digits to open this box.</small></span></label>
  </fieldset>` : `
  <label class="switch-row" for="lock">
    <span class="choice-icon">${icon('lock')}</span>
    <span><strong>Use passcode</strong><small>Require six digits to open this box.</small></span>
    <input id="lock" name="access" type="checkbox" value="locked" role="switch">
    <span class="switch-track" aria-hidden="true"></span>
  </label>`;
const protection = `<div class="protection">${choices}<div class="field-stack code" hidden>
  <label for="code">Six-digit passcode</label>
  <input id="code" type="password" inputmode="numeric" minlength="6" maxlength="6" pattern="[0-9]{6}" autocomplete="off" aria-describedby="code-help" disabled>
  <small id="code-help">Use six digits for this preview.</small>
</div></div>`;
const hero = `<header class="intro"><span class="hero-icon">${icon('folder')}</span>
  <h1>${concept.headline}</h1><p>${concept.description}</p></header>`;
const preview = `<aside class="live" aria-label="Live gallery preview">
  <span class="gallery-label">Gallery preview</span>
  <div class="gallery-card"><div id="box-art">${icon('folder')}</div>
  <div class="gallery-caption"><strong id="preview-title">Untitled box</strong><small id="preview-description">Empty box</small></div></div>
</aside>`;
const formBody = view === 'guided' ? `
  <ol class="steps" aria-label="Setup progress"><li aria-current="step"><span>1</span>Details</li><li><span>2</span>Access</li></ol>
  <section id="details-step">${fields}</section><section id="security-step" hidden>${protection}</section>`
  : view === 'privacy' ? protection + fields : fields + protection;
const form = `<form novalidate>${formBody}<p class="error" role="alert" hidden></p>
  <div class="actions">
    ${view === 'guided' ? '<button type="button" class="secondary" id="previous" hidden>Back</button>' : '<button type="reset" class="secondary">Reset</button>'}
    <button class="primary" type="submit">${view === 'guided' ? 'Continue' : 'Create box'} ${icon(view === 'guided' ? 'arrow' : 'check')}</button>
  </div></form>`;
const nav = Object.entries(concepts).map(([slug, data]) =>
  `<a href="${slug}.html"${slug === view ? ' aria-current="page"' : ''}>${data.name}</a>`).join('');
const background = view === 'sheet' ? `<div class="behind" aria-hidden="true"><h2>Your collections</h2><div><span>Studio references</span><span>Weekend away</span></div></div>` : '';
document.querySelector('#app').innerHTML = `<nav class="compare" aria-label="Compare box creation layouts">${nav}</nav>
  <div class="shell">
    <header class="appbar"><a class="icon-button" href="../home-concepts/gallery.html" aria-label="Back to gallery concept">${icon('back')}</a><strong>ShareBox</strong></header>
    <main>${background}<div class="layout">${hero}${view === 'preview' ? preview : ''}${form}</div></main>
  </div>
  <dialog aria-labelledby="complete-title"><span class="hero-icon">${icon('check')}</span>
    <h2 id="complete-title">Box created</h2><p id="complete-message"></p>
    <form method="dialog"><button class="primary" autofocus>Done</button></form>
  </dialog>`;

const element = selector => document.querySelector(selector);
const boxForm = element('main form');
const titleInput = element('#name');
const description = element('#description');
const code = element('#code');
const error = element('.error');
const submit = element('button[type="submit"]');
const dialog = element('dialog');
let step = 1;

function showError(message = '') {
  error.textContent = message;
  error.hidden = !message;
}

function update() {
  const locked = Boolean(element('input[name="access"][value="locked"]:checked'));
  element('.code').hidden = !locked;
  code.disabled = !locked;
  code.required = locked;
  if (view === 'preview') {
    element('#preview-title').textContent = titleInput.value.trim() || 'Untitled box';
    element('#preview-description').textContent = description.value.trim() || (locked ? 'Passcode required' : 'Empty box');
    element('#box-art').innerHTML = icon(locked ? 'lock' : 'folder');
  }
}

function showStep(next) {
  step = next;
  element('#details-step').hidden = next !== 1;
  element('#security-step').hidden = next !== 2;
  element('#previous').hidden = next === 1;
  const steps = document.querySelectorAll('.steps li');
  steps.forEach((item, index) => {
    if (index === next - 1) item.setAttribute('aria-current', 'step');
    else item.removeAttribute('aria-current');
  });
  element('h1').textContent = next === 1 ? concept.headline : 'Choose access';
  element('.intro p').textContent = next === 1 ? concept.description : 'Set an optional passcode before creating the box.';
  submit.innerHTML = next === 1 ? `Continue ${icon('arrow')}` : `Create box ${icon('check')}`;
  showError();
  (next === 1 ? titleInput : element('#lock')).focus();
}

boxForm.addEventListener('input', event => {
  if (event.target === code) code.value = code.value.replace(/[^0-9]/g, '');
  event.target.removeAttribute('aria-invalid');
  showError();
  update();
});

boxForm.addEventListener('reset', () => requestAnimationFrame(() => {
  boxForm.querySelectorAll('[aria-invalid]').forEach(field => field.removeAttribute('aria-invalid'));
  showError();
  update();
}));

boxForm.addEventListener('submit', event => {
  event.preventDefault();
  const title = titleInput.value.trim();
  if (!title) {
    if (view === 'guided' && step === 2) showStep(1);
    titleInput.setAttribute('aria-invalid', 'true');
    showError('Enter a box name.');
    titleInput.focus();
    return;
  }
  if (view === 'guided' && step === 1) {
    showStep(2);
    return;
  }
  if (!code.disabled && !/^[0-9]{6}$/.test(code.value)) {
    code.setAttribute('aria-invalid', 'true');
    showError('Enter a six-digit passcode.');
    code.focus();
    return;
  }
  element('#complete-message').textContent = `“${title}” was created in this preview.`;
  dialog.showModal();
});

element('#previous')?.addEventListener('click', () => showStep(1));
update();
