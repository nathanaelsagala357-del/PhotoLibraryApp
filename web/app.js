const API_BASE = 'http://localhost:8080/api';

let currentAlbum = null;
let currentPhoto = null;
let libraryData = [];

// DOM Elements
const albumListEl = document.getElementById('album-list');
const galleryEl = document.getElementById('gallery');
const emptyStateEl = document.getElementById('empty-state');
const currentAlbumTitleEl = document.getElementById('current-album-title');
const btnAddPhoto = document.getElementById('btn-add-photo');

// Modal Elements
const modal = document.getElementById('photo-modal');
const modalImage = document.getElementById('modal-image');
const modalTitle = document.getElementById('modal-title');
const modalCaption = document.getElementById('modal-caption');
const modalTags = document.getElementById('modal-tags');

// Initialization
async function init() {
    await fetchLibrary();
    setupEventListeners();
}

async function fetchLibrary() {
    try {
        const res = await fetch(`${API_BASE}/library`);
        const data = await res.json();
        libraryData = data.albums || [];
        renderAlbums();
        
        // Refresh current album view if one is selected
        if (currentAlbum) {
            const updated = libraryData.find(a => a.name === currentAlbum.name);
            if (updated) {
                currentAlbum = updated;
                renderGallery();
            } else {
                currentAlbum = null;
                renderEmptyState();
            }
        }
    } catch (e) {
        console.error('Failed to fetch library', e);
    }
}

async function sendCommand(action, data) {
    try {
        const res = await fetch(`${API_BASE}/command`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ action, data })
        });
        const result = await res.json();
        if (result.success) {
            await fetchLibrary();
            return true;
        } else {
            alert(result.error || 'Operation failed');
            return false;
        }
    } catch (e) {
        console.error(e);
        alert('Could not communicate with the server.');
        return false;
    }
}

function renderAlbums() {
    albumListEl.innerHTML = '';
    libraryData.forEach(album => {
        const li = document.createElement('li');
        li.className = 'album-item' + (currentAlbum && currentAlbum.name === album.name ? ' active' : '');
        li.innerHTML = `📁 <span>${encodeHTML(album.name)}</span>`;
        li.onclick = () => selectAlbum(album);
        albumListEl.appendChild(li);
    });
}

function selectAlbum(album) {
    currentAlbum = album;
    renderAlbums(); // Update active state
    renderGallery();
}

function renderEmptyState() {
    currentAlbumTitleEl.textContent = 'Select an Album';
    galleryEl.style.display = 'none';
    emptyStateEl.style.display = 'flex';
    btnAddPhoto.style.display = 'none';
}

function renderGallery() {
    if (!currentAlbum) return;

    currentAlbumTitleEl.textContent = currentAlbum.name;
    emptyStateEl.style.display = 'none';
    galleryEl.style.display = 'grid';
    btnAddPhoto.style.display = 'block';

    galleryEl.innerHTML = '';
    
    if (currentAlbum.photos.length === 0) {
        galleryEl.innerHTML = '<p style="grid-column: 1/-1; color: var(--text-secondary);">No photos in this album yet.</p>';
        return;
    }

    currentAlbum.photos.forEach(photo => {
        const card = document.createElement('div');
        card.className = 'photo-card';
        card.onclick = () => openPhotoModal(photo);

        const imgWrapper = document.createElement('div');
        imgWrapper.className = 'img-wrapper';
        
        const img = document.createElement('img');
        img.src = photo.url;
        img.onerror = () => { img.src = 'https://via.placeholder.com/300?text=Not+Found'; };

        const title = document.createElement('div');
        title.className = 'photo-title';
        title.textContent = photo.title;

        imgWrapper.appendChild(img);
        card.appendChild(imgWrapper);
        card.appendChild(title);
        galleryEl.appendChild(card);
    });
}

function openPhotoModal(photo) {
    currentPhoto = photo;
    modalImage.src = photo.url;
    modalImage.onerror = () => { modalImage.src = 'https://via.placeholder.com/300?text=Not+Found'; };
    
    modalTitle.textContent = photo.title;
    modalCaption.textContent = photo.caption || 'No caption.';
    
    modalTags.innerHTML = '';
    if (photo.tags && photo.tags.length > 0) {
        photo.tags.forEach(tag => {
            const span = document.createElement('span');
            span.className = 'tag-badge';
            span.textContent = tag;
            modalTags.appendChild(span);
        });
    }

    modal.classList.add('active');
}

function closePhotoModal() {
    modal.classList.remove('active');
    currentPhoto = null;
}

function setupEventListeners() {
    // Top-level
    document.getElementById('btn-create-album').onclick = async () => {
        const name = prompt('Enter new album name:');
        if (name && name.trim()) {
            await sendCommand('CREATE_ALBUM', { name: name.trim() });
        }
    };

    btnAddPhoto.onclick = async () => {
        if (!currentAlbum) return;
        const title = prompt('Enter photo title:');
        if (!title) return;
        const url = prompt('Enter photo URL or file path:');
        if (!url) return;

        await sendCommand('ADD_PHOTO', { 
            albumName: currentAlbum.name, 
            title: title.trim(), 
            url: url.trim() 
        });
    };

    // Modal
    document.getElementById('btn-close-modal').onclick = closePhotoModal;
    
    document.getElementById('btn-set-caption').onclick = async () => {
        if (!currentPhoto || !currentAlbum) return;
        const cap = prompt('Enter new caption:', currentPhoto.caption);
        if (cap !== null) {
            const success = await sendCommand('SET_CAPTION', {
                albumName: currentAlbum.name,
                title: currentPhoto.title,
                caption: cap.trim()
            });
            if (success) {
                // local update for instant feedback
                currentPhoto.caption = cap.trim();
                modalCaption.textContent = cap.trim() || 'No caption.';
            }
        }
    };

    document.getElementById('btn-add-tag').onclick = async () => {
        if (!currentPhoto || !currentAlbum) return;
        const tag = prompt('Enter new tag:');
        if (tag && tag.trim()) {
            const success = await sendCommand('ADD_TAG', {
                albumName: currentAlbum.name,
                title: currentPhoto.title,
                tag: tag.trim()
            });
            if (success) {
                // wait for fetchLibrary to complete
                const updatedAlbum = libraryData.find(a => a.name === currentAlbum.name);
                const updatedPhoto = updatedAlbum.photos.find(p => p.title === currentPhoto.title);
                openPhotoModal(updatedPhoto);
            }
        }
    };

    document.getElementById('btn-remove-photo').onclick = async () => {
        if (!currentPhoto || !currentAlbum) return;
        if (confirm(`Are you sure you want to delete '${currentPhoto.title}'?`)) {
            const success = await sendCommand('REMOVE_PHOTO', {
                albumName: currentAlbum.name,
                title: currentPhoto.title
            });
            if (success) {
                closePhotoModal();
            }
        }
    };
}

function encodeHTML(str) {
    return str.replace(/[\u00A0-\u9999<>\&]/g, function(i) {
        return '&#'+i.charCodeAt(0)+';';
    });
}

// Start
init();
