const dialog = document.querySelector('dialog');
const nextSteps = {
  signin: 'In ShareBox, this opens the account sign-in screen.',
  create: 'Sign in to name a new box and start adding items.',
  invites: 'Sign in to see boxes shared with your account.',
};

document.querySelectorAll('[data-action]').forEach(button => {
  button.addEventListener('click', () => {
    document.querySelector('#dialog-text').textContent = nextSteps[button.dataset.action];
    dialog.showModal();
  });
});
