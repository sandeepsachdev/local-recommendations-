(function () {
    'use strict';

    const form = document.getElementById('searchForm');
    const suburbSelect = document.getElementById('suburb');
    const categorySelect = document.getElementById('category');
    const radiusInput = document.getElementById('radius');
    const radiusLabel = document.getElementById('radiusLabel');
    const minRatingInput = document.getElementById('minRating');
    const minRatingLabel = document.getElementById('minRatingLabel');
    const sortSelect = document.getElementById('sort');
    const results = document.getElementById('results');
    const status = document.getElementById('status');
    const resultsTitle = document.getElementById('resultsTitle');
    const resultsMeta = document.getElementById('resultsMeta');
    const cardTemplate = document.getElementById('cardTemplate');
    const listTemplate = document.getElementById('listTemplate');
    const toggleButtons = document.querySelectorAll('.toggle-btn');

    let currentView = 'cards';
    let lastResponse = null;

    function updateRadiusLabel() {
        radiusLabel.textContent = `${radiusInput.value} km`;
    }

    function updateMinRatingLabel() {
        const v = parseFloat(minRatingInput.value);
        minRatingLabel.textContent = v === 0 ? 'Any' : `${v.toFixed(1)}+`;
    }

    radiusInput.addEventListener('input', updateRadiusLabel);
    minRatingInput.addEventListener('input', updateMinRatingLabel);
    updateRadiusLabel();
    updateMinRatingLabel();

    toggleButtons.forEach((btn) => {
        btn.addEventListener('click', () => {
            toggleButtons.forEach((b) => {
                b.classList.toggle('active', b === btn);
                b.setAttribute('aria-pressed', b === btn ? 'true' : 'false');
            });
            currentView = btn.dataset.view;
            if (lastResponse) render(lastResponse);
        });
    });

    form.addEventListener('submit', (e) => {
        e.preventDefault();
        submitSearch();
    });

    [suburbSelect, categorySelect, radiusInput, minRatingInput, sortSelect].forEach((el) => {
        el.addEventListener('change', () => {
            if (suburbSelect.value) submitSearch();
        });
    });

    async function submitSearch() {
        if (!suburbSelect.value) {
            showStatus('Please pick a Sydney suburb.', true);
            return;
        }

        const params = new URLSearchParams();
        params.set('suburb', suburbSelect.value);
        params.set('category', categorySelect.value);
        params.set('radiusKm', radiusInput.value);
        params.set('sort', sortSelect.value);

        const minRating = parseFloat(minRatingInput.value);
        if (minRating > 0) params.set('minRating', minRating.toFixed(1));

        showStatus('Searching…');
        try {
            const res = await fetch('/api/recommendations?' + params.toString());
            const data = await res.json();
            if (data.error) {
                showStatus(data.error, true);
                lastResponse = null;
                results.innerHTML = '';
                return;
            }
            hideStatus();
            lastResponse = data;
            render(data);
        } catch (err) {
            showStatus('Search failed: ' + err.message, true);
        }
    }

    function showStatus(text, isError) {
        status.textContent = text;
        status.classList.toggle('error', !!isError);
        status.hidden = false;
    }

    function hideStatus() {
        status.hidden = true;
        status.textContent = '';
    }

    function render(data) {
        const categoryLabel = categorySelect.options[categorySelect.selectedIndex].text;
        const place = data.location ? data.location.displayName : 'your suburb';
        resultsTitle.textContent = `${categoryLabel} near ${place}`;
        resultsMeta.textContent = `${data.places.length} result${data.places.length === 1 ? '' : 's'}`;

        results.classList.toggle('cards-view', currentView === 'cards');
        results.classList.toggle('list-view', currentView === 'list');
        results.innerHTML = '';

        if (data.places.length === 0) {
            showStatus('No places found. Try a different suburb, wider distance, or lower rating.', false);
            return;
        }

        const template = currentView === 'cards' ? cardTemplate : listTemplate;
        data.places.forEach((p) => {
            const node = template.content.firstElementChild.cloneNode(true);
            populateCard(node, p);
            results.appendChild(node);
        });
    }

    function populateCard(node, place) {
        const photo = node.querySelector('.card-photo, .row-photo');
        if (place.photoUrl) {
            photo.style.backgroundImage = `url('${place.photoUrl}')`;
            photo.setAttribute('aria-label', place.name);
        }

        node.querySelector('.place-name').textContent = place.name;

        const openBadge = node.querySelector('.open-badge');
        if (place.openingHours && place.openingHours.length) {
            openBadge.hidden = false;
            openBadge.textContent = place.openNow ? 'Open now' : 'Closed';
            openBadge.classList.toggle('closed', !place.openNow);
        }

        const ratingEl = node.querySelector('.rating');
        if (place.rating != null) {
            const stars = '★'.repeat(Math.round(place.rating));
            ratingEl.innerHTML = `<span class="stars">${stars}</span>${place.rating.toFixed(1)}` +
                (place.reviewCount ? ` <span class="muted">(${place.reviewCount})</span>` : '');
        } else {
            ratingEl.textContent = 'No rating yet';
        }

        node.querySelector('.distance').textContent = `${place.distanceKm.toFixed(1)} km away`;

        const addressEl = node.querySelector('.address');
        if (addressEl) addressEl.textContent = place.address || '';

        if (currentView === 'cards') {
            const hoursContainer = node.querySelector('.hours');
            if (place.openingHours && place.openingHours.length) {
                hoursContainer.hidden = false;
                const list = document.createElement('div');
                list.className = 'hours-content';
                list.innerHTML = place.openingHours.map((h) => `<div>${escapeHtml(h)}</div>`).join('');
                const toggle = document.createElement('button');
                toggle.type = 'button';
                toggle.className = 'hours-toggle';
                toggle.textContent = 'Opening hours';
                toggle.addEventListener('click', () => {
                    hoursContainer.classList.toggle('expanded');
                });
                hoursContainer.appendChild(toggle);
                const wrap = document.createElement('div');
                wrap.className = 'hours-list';
                wrap.appendChild(list);
                hoursContainer.appendChild(wrap);
            }

            const reviewsContainer = node.querySelector('.reviews');
            if (place.topReviews && place.topReviews.length) {
                reviewsContainer.hidden = false;
                place.topReviews.slice(0, 2).forEach((r) => {
                    const item = document.createElement('div');
                    item.className = 'review-item';
                    const stars = '★'.repeat(Math.round(r.rating));
                    item.innerHTML = `
                        <div class="review-meta">${escapeHtml(r.author)} · <span style="color:var(--star)">${stars}</span> · ${escapeHtml(r.relativeTime || '')}</div>
                        <div>${escapeHtml(r.text)}</div>
                    `;
                    reviewsContainer.appendChild(item);
                });
            }
        }

        const directions = node.querySelector('.directions');
        const dest = encodeURIComponent(`${place.name} ${place.address || ''}`.trim());
        directions.href = `https://www.google.com/maps/dir/?api=1&destination=${dest}` +
            `&destination_place_id=${place.id || ''}`;

        const website = node.querySelector('.website');
        if (place.website) {
            website.hidden = false;
            website.href = place.website;
        }

        const phone = node.querySelector('.phone');
        if (place.phone) {
            phone.hidden = false;
            phone.href = 'tel:' + place.phone.replace(/[^0-9+]/g, '');
            phone.textContent = place.phone;
        }
    }

    function escapeHtml(s) {
        if (s == null) return '';
        return String(s)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }
})();
