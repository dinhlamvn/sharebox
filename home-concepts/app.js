const views = {
  library: ['Library', 'A balanced home for boxes and recent saves.', 'index.html'],
  search: ['Search first', 'Find a saved item by title, type, or box.', 'search.html'],
  boxes: ['Boxes first', 'Put your collections and pinned boxes up front.', 'boxes.html'],
  activity: ['Recent activity', 'Resume with the items you saved most recently.', 'activity.html'],
  gallery: ['Visual gallery', 'Browse mixed-media boxes with photo and file previews.', 'gallery.html'],
};

const icons = {
  brand: 'M3 7l9-5 9 5v10l-9 5-9-5z M3 7l9 5 9-5 M12 12v10 M7.5 4.5l9 5',
  folder: 'M3 7a2 2 0 0 1 2-2h5l2 2h7a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z',
  search: 'M21 21l-4-4 M19 11a8 8 0 1 1-16 0 8 8 0 0 1 16 0z',
  plus: 'M12 5v14 M5 12h14',
  transfer: 'M4 8h16l-4-4 M20 16H4l4 4',
  settings: 'M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8z M12 2v3 M12 19v3 M2 12h3 M19 12h3 M5 5l2 2 M17 17l2 2 M19 5l-2 2 M7 17l-2 2',
  arrow: 'M5 12h14 M13 6l6 6-6 6',
  link: 'M10 13a4 4 0 0 0 6 0l4-4a4 4 0 0 0-6-6l-2 2 M14 11a4 4 0 0 0-6 0l-4 4a4 4 0 0 0 6 6l2-2',
  file: 'M6 3h8l4 4v14H6z M14 3v5h4 M9 12h6 M9 16h6',
  note: 'M4 4h16v12l-4 4H4z M16 20v-4h4 M8 8h8 M8 12h5',
  photo: 'M3 4h18v16H3z M3 16l5-5 4 4 3-3 6 5 M17 8h.01',
  compass: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18z M9 15l2-5 5-2-2 5z',
  download: 'M12 3v12 M7 10l5 5 5-5 M4 17v4h16v-4',
  user: 'M12 3a4 4 0 1 0 0 8 4 4 0 0 0 0-8z M4 21v-2a8 8 0 0 1 16 0v2',
  close: 'M6 6l12 12 M18 6L6 18',
  more: 'M5 12h.01 M12 12h.01 M19 12h.01',
};
const icon = name => '<svg aria-hidden="true" viewBox="0 0 24 24"><path d="' + icons[name] + '"/></svg>';
const view = document.body.dataset.view;
const boxes = [
  { id: 'studio', title: 'Studio references', icon: 'folder', tone: 'mauve' },
  { id: 'weekend', title: 'Weekend away', icon: 'folder', tone: 'green', cover: 'coast' },
  { id: 'paperwork', title: 'Paperwork', icon: 'folder', tone: 'sand' },
  { id: 'recipes', title: 'Recipes to keep', icon: 'folder', tone: 'rose', cover: 'food' },
];
const items = [
  { id: 'coast', title: 'A morning on the coast', box: 'weekend', type: 'Photos', icon: 'photo', time: '10:42 AM', day: 'Today', detail: 'A photo reference for the coast trip.', cover: 'coast' },
  { id: 'color', title: 'Color studies', box: 'studio', type: 'Links', icon: 'link', time: '9:15 AM', day: 'Today', detail: 'References for building a warm, accessible color palette.' },
  { id: 'itinerary', title: 'Weekend itinerary', box: 'weekend', type: 'Notes', icon: 'note', time: '8:30 AM', day: 'Today', detail: 'Saturday · coffee, the coastal walk, then dinner in town.' },
  { id: 'receipt', title: 'Camera receipt.pdf', box: 'paperwork', type: 'Files', icon: 'file', time: '4:48 PM', day: 'Yesterday', detail: 'PDF preview · 284 KB' },
  { id: 'market', title: 'Saturday market finds', box: 'recipes', type: 'Photos', icon: 'photo', time: '1:10 PM', day: 'Yesterday', detail: 'Ingredients to try in next week’s recipes.', cover: 'food' },
  { id: 'ideas', title: 'Cover layout ideas', box: 'studio', type: 'Notes', icon: 'note', time: '10:15 AM', day: 'Yesterday', detail: 'Try an oversized title and one lead image.' },
];
const state = { query: '', filter: 'All', box: null };
const filters = ['All', 'Links', 'Notes', 'Photos', 'Files'];
const nameOfBox = id => boxes.find(box => box.id === id)?.title ?? 'Library';
const escape = value => String(value).replace(/[&<>"']/g, char => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));
const button = (label, symbol, action, style = 'tonal') =>
  '<button class="btn ' + style + '" data-action="' + action + '">' + icon(symbol) + '<span>' + label + '</span></button>';
const iconButton = (label, symbol, action) =>
  '<button class="icon-btn" aria-label="' + label + '" title="' + label + '" data-action="' + action + '">' + icon(symbol) + '</button>';
const header = (title, hint = '') => '<div class="section-heading"><h2>' + title + '</h2>' + hint + '</div>';
const badge = (symbol, tone) => '<span class="glyph ' + tone + '">' + icon(symbol) + '</span>';
const heading = {
  library: ['Your library', 'Pick up where you left off or open a box.'],
  search: ['Find anything you saved', 'Search across your boxes, files, links, and notes.'],
  boxes: ['Your boxes', 'Keep related files, notes, and links together.'],
  activity: ['Recently saved', 'Pick up with your latest files, links, notes, and photos.'],
  gallery: ['Your collections', 'Browse your boxes and the things you’ve saved in them.'],
};

function searchBar() {
  return '<div class="searchbar">' + icon('search') +
    '<input type="search" id="search" aria-label="Search library" placeholder="Search your library" autocomplete="off">' +
    iconButton('Clear search', 'close', 'clear') + '</div>';
}

function chips() {
  return '<div class="chips" aria-label="Filter by item type">' + filters.map(type =>
    '<button class="chip" data-filter="' + type + '" aria-pressed="' + (type === state.filter) + '">' + type + '</button>').join('') + '</div>';
}

function boxCards(list = boxes) {
  return '<div class="box-grid">' + list.map(box => {
    const count = items.filter(item => item.box === box.id).length;
    return '<button class="box-card ' + box.tone + (box.cover ? ' with-cover' : '') + '" data-box="' + box.id + '">' +
      (box.cover ? '<span class="box-cover ' + box.cover + '"></span>' : '') +
      badge(box.icon, box.tone) + '<span class="box-copy"><strong>' + escape(box.title) + '</strong><small>' + count + (count === 1 ? ' item' : ' items') + '</small></span>' +
      '<span class="box-arrow">' + icon('arrow') + '</span></button>';
  }).join('') + '</div>';
}

function rows(list) {
  return '<div class="list">' + list.map(item =>
    '<div class="file-row"><button class="file-main" data-item="' + item.id + '">' +
    badge(item.icon, item.type.toLowerCase()) + '<span class="file-copy"><strong>' + escape(item.title) + '</strong><small>' +
    escape(nameOfBox(item.box)) + ' · ' + item.type + '</small></span>' +
    '<span class="file-time">' + item.time + '</span></button>' +
    iconButton('Options for ' + escape(item.title), 'more', 'more:' + item.id) + '</div>').join('') + '</div>';
}

function tiles(list) {
  return '<div class="tile-grid">' + list.map(item =>
    '<button class="tile" data-item="' + item.id + '">' +
    '<span class="tile-cover ' + (item.cover ?? item.type.toLowerCase()) + '">' +
    (item.cover ? '' : icon(item.icon)) + '</span><span class="tile-copy"><strong>' + escape(item.title) + '</strong><small>' +
    escape(nameOfBox(item.box)) + ' · ' + item.type + '</small></span></button>').join('') + '</div>';
}

function renderContent() {
  const query = state.query.trim().toLowerCase();
  const active = query || state.filter !== 'All' || state.box;
  const visibleItems = items.filter(item =>
    (!state.box || item.box === state.box) &&
    (state.filter === 'All' || item.type === state.filter) &&
    [item.title, nameOfBox(item.box), item.type, item.detail].some(field => field.toLowerCase().includes(query))
  );
  const visibleBoxes = query && !state.box && state.filter === 'All'
    ? boxes.filter(box => box.title.toLowerCase().includes(query)) : [];

  let content;
  if (active) {
    content = (visibleBoxes.length ? header('Matching boxes') + boxCards(visibleBoxes) : '') +
      header(state.box ? escape(nameOfBox(state.box)) : query ? 'Search results' : state.filter,
        state.box ? button('All boxes', 'close', 'reset', 'quiet') : '') +
      (visibleItems.length ? (view === 'gallery' ? tiles(visibleItems) : rows(visibleItems)) : '<p class="empty">No matching items.</p>');
  } else if (view === 'activity') {
    content = ['Today', 'Yesterday'].map(day => '<section class="timeline">' + header(day) + rows(items.filter(item => item.day === day))).join('') +
      '<section>' + header('Your boxes') + boxCards() + '</section>';
  } else if (view === 'boxes') {
    content = header('Pinned boxes') + boxCards(boxes.slice(0, 2)) + header('More boxes') + boxCards(boxes.slice(2)) +
      header('Recently saved') + rows(items.slice(0, 3));
  } else if (view === 'gallery') {
    content = header('Boxes') + boxCards() + header('Recent saves') + tiles(items);
  } else if (view === 'search') {
    content = header('Recent saves') + rows(items) + header('Browse boxes') + boxCards();
  } else {
    content = '<div class="library-columns"><section>' + header('Boxes') + boxCards() +
      '</section><section>' + header('Recent saves') + rows(items) + '</section></div>';
  }
  document.querySelector('#results').innerHTML = content;
  document.querySelectorAll('[data-filter]').forEach(chip => {
    chip.setAttribute('aria-pressed', String(chip.dataset.filter === state.filter));
  });
}

const destinations = [['Files', 'folder'], ['Discover', 'compass'], ['Downloads', 'download'], ['Profile', 'user']];
const navigation = destinations.map(([title, symbol]) => '<button data-action="' + title.toLowerCase() + '"' +
  (title === 'Files' ? ' aria-current="page"' : '') + '><span>' + icon(symbol) + '</span>' + title + '</button>').join('');
const [title, subtitle] = heading[view];

document.querySelector('#app').innerHTML =
  '<header class="compare"><div class="compare-inner"><span>Home concepts</span><nav aria-label="Choose a home concept">' +
  Object.entries(views).map(([key, [label, description, href]]) =>
    '<a href="' + href + '" title="' + description + '"' + (key === view ? ' aria-current="page"' : '') + '>' + label + '</a>').join('') +
  '</nav></div></header>' +
  '<div class="app-shell"><header class="appbar"><div class="brand">' + badge('brand', 'brand-icon') +
  '<span>ShareBox</span></div><div class="app-actions">' + button('Transfers', 'transfer', 'transfer', 'quiet') +
  iconButton('Settings', 'settings', 'settings') + '</div></header>' +
  '<nav class="destinations" aria-label="App navigation">' + navigation + '</nav>' +
  '<main><div class="intro"><div><h1>' + title + '</h1><p>' + subtitle + '</p></div><div class="intro-actions">' +
  button('New box', 'folder', 'new-box', 'outline') + button('Add content', 'plus', 'add', 'filled') +
  '</div></div><div class="find">' + searchBar() + chips() + '</div><div id="results" aria-live="polite"></div></main>' +
  '<div class="mobile-fab">' + button('Add content', 'plus', 'add', 'filled') + '</div></div>';
renderContent();

const sheet = document.querySelector('#sheet');
const status = document.querySelector('#status');

function showSheet(title, content) {
  sheet.innerHTML = '<div class="sheet-heading"><h2 id="sheet-title">' + escape(title) + '</h2>' +
    iconButton('Close dialog', 'close', 'close') + '</div>' + content;
  if (!sheet.open) sheet.showModal();
}

function message(text) {
  status.textContent = text;
  window.clearTimeout(message.timer);
  message.timer = window.setTimeout(() => { status.textContent = ''; }, 3000);
}

function showItem(item) {
  showSheet(item.title, (item.cover ? '<div class="preview ' + item.cover + '"></div>' : '') +
    '<p class="meta">' + escape(nameOfBox(item.box)) + ' · ' + item.type + '</p><p>' + escape(item.detail) + '</p>');
}

document.querySelector('#search').addEventListener('input', event => {
  state.query = event.target.value;
  renderContent();
});

document.addEventListener('click', event => {
  const control = event.target.closest('button');
  if (!control) return;
  if (control.dataset.filter) {
    state.filter = control.dataset.filter;
    renderContent();
    return;
  }
  if (control.dataset.box) {
    state.box = control.dataset.box;
    state.query = '';
    state.filter = 'All';
    document.querySelector('#search').value = '';
    renderContent();
    document.querySelector('#results h2')?.scrollIntoView({block: 'nearest'});
    return;
  }
  if (control.dataset.item) {
    showItem(items.find(item => item.id === control.dataset.item));
    return;
  }
  const action = control.dataset.action;
  if (action?.startsWith('more:')) {
    const item = items.find(entry => entry.id === action.split(':')[1]);
    showSheet(item.title, '<div class="sheet-actions"><button class="btn tonal" data-item="' + item.id + '">' + icon(item.icon) +
      '<span>Open preview</span></button>' + button('Open box', 'folder', 'open-box:' + item.box) + '</div>');
  } else if (action?.startsWith('open-box:')) {
    sheet.close();
    state.box = action.split(':')[1];
    state.filter = 'All';
    state.query = '';
    document.querySelector('#search').value = '';
    renderContent();
  } else if (action === 'close') {
    sheet.close();
  } else if (action === 'clear') {
    state.query = '';
    const search = document.querySelector('#search');
    search.value = '';
    renderContent();
    search.focus();
  } else if (action === 'reset' || action === 'files') {
    Object.assign(state, {query: '', filter: 'All', box: null});
    document.querySelector('#search').value = '';
    renderContent();
  } else if (action === 'new-box') {
    showSheet('New box', '<form id="new-box-form"><label for="box-name">Box name</label>' +
      '<input id="box-name" name="name" required maxlength="40" autofocus><button class="btn filled" type="submit">Create box</button></form>');
  } else if (action === 'add') {
    showSheet('Add content', '<div class="sheet-actions">' +
      [['File','file'],['Photo','photo'],['Link','link'],['Note','note']].map(([label, symbol]) =>
        button(label, symbol, 'sample:' + label)).join('') + '</div>');
  } else if (action?.startsWith('sample:')) {
    sheet.close();
    message(action.split(':')[1] + ' capture opens in the Android app.');
  } else if (action === 'transfer') {
    showSheet('Transfers', '<p>Export a box package or import one from a file or transfer code in the Android app.</p>');
  } else if (['settings', 'discover', 'downloads', 'profile'].includes(action)) {
    showSheet(action[0].toUpperCase() + action.slice(1), '<p>This destination opens in the Android app.</p>');
  }
});
sheet.addEventListener('submit', event => {
  event.preventDefault();
  const name = new FormData(event.target).get('name').trim();
  if (!name) return;
  boxes.unshift({id: 'box-' + Date.now(), title: name, icon: 'folder', tone: 'mauve'});
  Object.assign(state, {query: '', filter: 'All', box: null});
  document.querySelector('#search').value = '';
  sheet.close();
  renderContent();
  message('Box created for this preview.');
});
