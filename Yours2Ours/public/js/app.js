'use strict';

const state = { users: [], me: null, bookTarget: null, reviewTarget: null };
const LABELS = {
  skill: 'Skill level (optional)',
  space: 'Size or capacity (optional)',
  amenity: 'Equipment and condition (optional)',
  supply: 'Quantity (optional)'
};
const TYPE_NAMES = { skill: 'Skill', space: 'Space', amenity: 'Amenity', supply: 'Supply' };
const MODE_NAMES = { offer: 'Offer', exchange: 'Exchange', lend: 'Lend', donate: 'Donate' };

const $ = (sel, root = document) => root.querySelector(sel);
const $$ = (sel, root = document) => Array.from(root.querySelectorAll(sel));

function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => (
    { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch]
  ));
}

async function api(path, options = {}) {
  const res = await fetch('/api/' + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.error || 'Something went wrong. Please try again.');
  return data;
}

function post(path, body) { return api(path, { method: 'POST', body: JSON.stringify(body) }); }
function put(path, body) { return api(path, { method: 'PUT', body: JSON.stringify(body) }); }

function say(el, text, ok) {
  el.textContent = text;
  el.className = 'msg ' + (text ? (ok ? 'success' : 'error') : '');
}

function val(id) { return $('#' + id).value.trim(); }

function stars(avg, count) {
  return count ? `★ ${avg} (${count} review${count === 1 ? '' : 's'})` : 'No reviews yet';
}

function needUser(msgEl) {
  if (state.me) return true;
  say(msgEl, 'Please create or select a profile first (Profile tab).', false);
  return false;
}

/* ---------- tabs ---------- */

function showTab(name) {
  $$('.tabs button').forEach(b => b.setAttribute('aria-selected', String(b.dataset.tab === name)));
  $$('.panel').forEach(p => { p.hidden = p.id !== 'tab-' + name; });
  say($('#global-msg'), '', true);
  const loaders = {
    browse: loadResources, requests: loadRequests, matches: loadMatches,
    bookings: loadBookings, profile: loadProfile
  };
  if (loaders[name]) loaders[name]();
}

/* ---------- users ---------- */

async function loadUsers() {
  state.users = await api('users');
  const select = $('#acting-as');
  if (!state.users.length) {
    select.innerHTML = '<option value="">No profiles yet</option>';
    state.me = null;
    return;
  }
  if (!state.users.some(u => u.id === state.me)) state.me = state.users[0].id;
  select.innerHTML = state.users.map(u =>
    `<option value="${u.id}" ${u.id === state.me ? 'selected' : ''}>${esc(u.name)}</option>`).join('');
}

function currentUser() { return state.users.find(u => u.id === state.me); }

/* ---------- browse ---------- */

function resourceCard(r) {
  const mine = r.ownerId === state.me;
  return `<article class="card type-${esc(r.type)}">
    <span class="badge">${TYPE_NAMES[r.type]}</span><span class="badge">${MODE_NAMES[r.mode]}</span>
    <h3>${esc(r.title)}</h3>
    <p>${esc(r.description)}</p>
    ${r.details ? `<p class="meta">${esc(r.details)}</p>` : ''}
    <p class="meta">Shared by ${esc(r.ownerName)} · ${esc(r.ownerLocation)} · ${stars(r.ownerRating, r.ownerReviews)}</p>
    ${mine ? '<p class="meta">This is your listing.</p>'
           : `<div class="actions"><button type="button" class="btn small" data-book="${r.id}" data-title="${esc(r.title)}">Book</button></div>`}
  </article>`;
}

async function loadResources() {
  const params = new URLSearchParams({ type: $('#f-type').value, q: $('#f-q').value.trim() });
  const list = await api('resources?' + params);
  $('#resource-list').innerHTML = list.length
    ? list.map(resourceCard).join('')
    : '<p class="empty">No resources found yet. Share something from the Share tab.</p>';
}

/* ---------- share ---------- */

async function submitShare(e) {
  e.preventDefault();
  const msg = $('#share-msg');
  if (!needUser(msg)) return;
  if (!val('s-title')) return say(msg, 'Please enter a title.', false);
  if (!val('s-desc')) return say(msg, 'Please enter a description.', false);
  try {
    await post('resources', {
      ownerId: state.me, type: val('s-type'), mode: val('s-mode'),
      title: val('s-title'), description: val('s-desc'), detail: val('s-detail')
    });
    say(msg, 'Your resource has been posted.', true);
    e.target.reset();
    $('#s-detail-label').textContent = LABELS.skill;
  } catch (err) { say(msg, err.message, false); }
}

/* ---------- requests ---------- */

async function loadRequests() {
  const list = await api('requests');
  $('#request-list').innerHTML = list.length
    ? list.map(r => `<article class="card type-${esc(r.type)}">
        <span class="badge">${TYPE_NAMES[r.type]}</span>
        <h3>${esc(r.title)}</h3><p>${esc(r.description)}</p>
        <p class="meta">Requested by ${esc(r.userName)} · ${esc(r.userLocation)}</p></article>`).join('')
    : '<p class="empty">No requests yet.</p>';
}

async function submitRequest(e) {
  e.preventDefault();
  const msg = $('#request-msg');
  if (!needUser(msg)) return;
  if (!val('r-title')) return say(msg, 'Please enter a title.', false);
  if (!val('r-desc')) return say(msg, 'Please enter a description.', false);
  try {
    await post('requests', { userId: state.me, type: val('r-type'), title: val('r-title'), description: val('r-desc') });
    say(msg, 'Your request has been posted.', true);
    e.target.reset();
    loadRequests();
  } catch (err) { say(msg, err.message, false); }
}

/* ---------- matches ---------- */

async function loadMatches() {
  const box = $('#match-list');
  if (!state.me) { box.innerHTML = '<p class="empty">Create or select a profile to see matches.</p>'; return; }
  const list = await api('matches?userId=' + state.me);
  box.innerHTML = list.length
    ? list.map(m => {
        const mine = m.direction === 'for-your-request';
        return `<article class="card type-${esc(m.resource.type)}">
          <span class="badge">${mine ? 'Fits your request' : 'Someone needs yours'}</span>
          <h3>${mine ? esc(m.resource.title) : esc(m.request.title)}</h3>
          <p class="meta">${mine
            ? `Your request: ${esc(m.request.title)}<br>Offered by ${esc(m.resource.ownerName)} (${esc(m.resource.ownerLocation)})`
            : `Your listing: ${esc(m.resource.title)}<br>Requested by ${esc(m.request.userName)} (${esc(m.request.userLocation)})`}</p>
          ${mine ? `<div class="actions"><button type="button" class="btn small" data-book="${m.resource.id}" data-title="${esc(m.resource.title)}">Book</button></div>` : ''}
        </article>`;
      }).join('')
    : '<p class="empty">No matches yet. Post a request or share a resource to find matches.</p>';
}

/* ---------- bookings ---------- */

async function loadBookings() {
  const box = $('#booking-list');
  if (!state.me) { box.innerHTML = '<p class="empty">Create or select a profile to see bookings.</p>'; return; }
  const list = await api('bookings?userId=' + state.me);
  box.innerHTML = list.length
    ? list.map(b => {
        const isOwner = b.ownerId === state.me;
        const buttons = [];
        if (b.status === 'pending') {
          if (isOwner) buttons.push(`<button type="button" class="btn small" data-status="completed" data-id="${b.id}">Mark completed</button>`);
          buttons.push(`<button type="button" class="btn small ghost" data-status="cancelled" data-id="${b.id}">Cancel</button>`);
        }
        if (b.status === 'completed' && !isOwner && !b.reviewed) {
          buttons.push(`<button type="button" class="btn small" data-review="${b.id}">Leave a review</button>`);
        }
        return `<article class="card type-${esc(b.type)}">
          <span class="badge ${esc(b.status)}">${esc(b.status)}</span>
          <h3>${esc(b.resourceTitle)}</h3>
          <p class="meta">${esc(b.date)} at ${esc(b.time)}</p>
          <p class="meta">${isOwner ? `Booked by ${esc(b.userName)}` : `Shared by ${esc(b.ownerName)}`}</p>
          ${b.note ? `<p>${esc(b.note)}</p>` : ''}
          ${b.reviewed ? '<p class="meta">Reviewed</p>' : ''}
          <div class="actions">${buttons.join('')}</div>
        </article>`;
      }).join('')
    : '<p class="empty">No bookings yet.</p>';
}

function openBooking(resourceId, title) {
  if (!needUser($('#global-msg'))) return;
  state.bookTarget = Number(resourceId);
  $('#book-title').textContent = 'Book: ' + title;
  $('#b-date').min = new Date().toISOString().slice(0, 10);
  $('#book-form').reset();
  say($('#book-msg'), '', true);
  $('#book-dialog').showModal();
}

async function submitBooking(e) {
  e.preventDefault();
  const msg = $('#book-msg');
  if (!val('b-date')) return say(msg, 'Please choose a date.', false);
  if (val('b-date') < new Date().toISOString().slice(0, 10)) return say(msg, 'Date cannot be in the past.', false);
  if (!val('b-time')) return say(msg, 'Please choose a time.', false);
  try {
    await post('bookings', {
      resourceId: state.bookTarget, userId: state.me,
      date: val('b-date'), time: val('b-time'), note: val('b-note')
    });
    $('#book-dialog').close();
    showTab('bookings');
    say($('#global-msg'), 'Booking confirmed.', true);
  } catch (err) { say(msg, err.message, false); }
}

async function changeStatus(id, status) {
  try {
    await post(`bookings/${id}/status`, { userId: state.me, status });
    loadBookings();
  } catch (err) { say($('#global-msg'), err.message, false); }
}

/* ---------- reviews ---------- */

function openReview(bookingId) {
  state.reviewTarget = Number(bookingId);
  $('#review-form').reset();
  say($('#review-msg'), '', true);
  $('#review-dialog').showModal();
}

async function submitReview(e) {
  e.preventDefault();
  const msg = $('#review-msg');
  try {
    await post('reviews', {
      bookingId: state.reviewTarget, reviewerId: state.me,
      rating: val('rv-rating'), comment: val('rv-comment')
    });
    $('#review-dialog').close();
    say($('#global-msg'), 'Thank you for your feedback.', true);
    await loadUsers();
    loadBookings();
  } catch (err) { say(msg, err.message, false); }
}

/* ---------- profile ---------- */

async function loadProfile() {
  await loadUsers();
  const me = currentUser();
  $('#e-name').value = me ? me.name : '';
  $('#e-location').value = me ? me.location : '';
  $('#e-bio').value = me ? me.bio : '';
  $('#member-list').innerHTML = state.users.length
    ? state.users.map(u => `<article class="card">
        <h3>${esc(u.name)}</h3>
        <p class="meta">${esc(u.location)} · ${stars(u.avgRating, u.reviewCount)}</p>
        ${u.bio ? `<p>${esc(u.bio)}</p>` : ''}</article>`).join('')
    : '<p class="empty">No members yet.</p>';
  const mine = $('#my-reviews');
  if (!me) { mine.innerHTML = '<p class="empty">Select a profile to see reviews.</p>'; return; }
  const reviews = await api('reviews?userId=' + me.id);
  mine.innerHTML = reviews.length
    ? reviews.map(r => `<article class="card"><span class="badge">${'★'.repeat(r.rating)}</span>
        <h3>${esc(r.resourceTitle)}</h3>
        ${r.comment ? `<p>${esc(r.comment)}</p>` : ''}
        <p class="meta">From ${esc(r.reviewerName)}</p></article>`).join('')
    : '<p class="empty">No reviews yet.</p>';
}

async function submitRegister(e) {
  e.preventDefault();
  const msg = $('#register-msg');
  const email = val('u-email');
  if (!val('u-name')) return say(msg, 'Please enter your name.', false);
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) return say(msg, 'Please enter a valid email address.', false);
  if (!val('u-location')) return say(msg, 'Please enter your neighborhood or location.', false);
  try {
    const user = await post('users', { name: val('u-name'), email, location: val('u-location'), bio: val('u-bio') });
    state.me = user.id;
    say(msg, 'Profile created. You are now acting as ' + user.name + '.', true);
    e.target.reset();
    await loadUsers();
    loadProfile();
  } catch (err) { say(msg, err.message, false); }
}

async function submitEdit(e) {
  e.preventDefault();
  const msg = $('#edit-msg');
  if (!needUser(msg)) return;
  if (!val('e-name')) return say(msg, 'Please enter your name.', false);
  if (!val('e-location')) return say(msg, 'Please enter your neighborhood or location.', false);
  try {
    await put('users/' + state.me, { name: val('e-name'), location: val('e-location'), bio: val('e-bio') });
    say(msg, 'Profile updated.', true);
    loadProfile();
  } catch (err) { say(msg, err.message, false); }
}

/* ---------- wiring ---------- */

document.addEventListener('click', e => {
  const t = e.target.closest('button');
  if (!t) return;
  if (t.dataset.tab) showTab(t.dataset.tab);
  else if (t.dataset.book) openBooking(t.dataset.book, t.dataset.title);
  else if (t.dataset.status) changeStatus(t.dataset.id, t.dataset.status);
  else if (t.dataset.review) openReview(t.dataset.review);
  else if (t.hasAttribute('data-close')) t.closest('dialog').close();
});

$('#acting-as').addEventListener('change', e => {
  state.me = Number(e.target.value) || null;
  const active = $$('.tabs button').find(b => b.getAttribute('aria-selected') === 'true');
  showTab(active ? active.dataset.tab : 'browse');
});
$('#filter-form').addEventListener('submit', e => e.preventDefault());
$('#f-q').addEventListener('input', loadResources);
$('#f-type').addEventListener('change', loadResources);
$('#s-type').addEventListener('change', e => { $('#s-detail-label').textContent = LABELS[e.target.value]; });
$('#share-form').addEventListener('submit', submitShare);
$('#request-form').addEventListener('submit', submitRequest);
$('#book-form').addEventListener('submit', submitBooking);
$('#review-form').addEventListener('submit', submitReview);
$('#register-form').addEventListener('submit', submitRegister);
$('#edit-form').addEventListener('submit', submitEdit);



const STORAGE_KEY = "yours2ours_database";

function getDatabase() {
    try {
        const saved = localStorage.getItem(STORAGE_KEY);

        if (saved) {
            return JSON.parse(saved);
        }
    } catch (error) {
        console.error("Could not read local database:", error);
    }

    return {
        users: [],
        resources: [],
        requests: [],
        bookings: [],
        reviews: [],
        nextId: 1
    };
}

function saveDatabase(db) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
}

function createId(db) {
    return db.nextId++;
}

function findUser(db, id) {
    return db.users.find(u => Number(u.id) === Number(id));
}

function getResourceDetails(db, resource) {
    const owner = findUser(db, resource.ownerId);

    const reviews = db.reviews.filter(review => {
        const booking = db.bookings.find(
            b => Number(b.id) === Number(review.bookingId)
        );

        return booking &&
            Number(booking.resourceId) === Number(resource.id);
    });

    const average = reviews.length
        ? reviews.reduce((sum, r) => sum + Number(r.rating), 0) / reviews.length
        : 0;

    return {
        ...resource,
        ownerName: owner?.name || "Unknown member",
        ownerLocation: owner?.location || "",
        ownerRating: Number(average.toFixed(1)),
        ownerReviews: reviews.length
    };
}

function getBookingDetails(db, booking) {
    const resource = db.resources.find(
        r => Number(r.id) === Number(booking.resourceId)
    );

    const owner = resource ? findUser(db, resource.ownerId) : null;
    const user = findUser(db, booking.userId);

    return {
        ...booking,
        type: resource?.type || "",
        resourceTitle: resource?.title || "Deleted resource",
        ownerId: resource?.ownerId,
        ownerName: owner?.name || "Unknown member",
        userName: user?.name || "Unknown member"
    };
}


// API REPLACEMENT


async function api(path, options = {}) {

    const db = getDatabase();

    const method = options.method || "GET";

    const body = options.body
        ? JSON.parse(options.body)
        : {};

    const [endpoint, queryString = ""] = path.split("?");

    const params = new URLSearchParams(queryString);

    
    // USERS
   

    if (endpoint === "users" && method === "GET") {
        return db.users;
    }

    if (endpoint === "users" && method === "POST") {

        const email = body.email.trim().toLowerCase();

        if (db.users.some(u => u.email.toLowerCase() === email)) {
            throw new Error("This email is already registered.");
        }

        const user = {
            id: createId(db),
            name: body.name,
            email: body.email,
            location: body.location,
            bio: body.bio || "",
            createdAt: new Date().toISOString()
        };

        db.users.push(user);
        saveDatabase(db);

        return user;
    }

    if (endpoint.startsWith("users/") && method === "PUT") {

        const id = Number(endpoint.split("/")[1]);

        const user = findUser(db, id);

        if (!user) throw new Error("User not found.");

        user.name = body.name;
        user.location = body.location;
        user.bio = body.bio || "";

        saveDatabase(db);

        return user;
    }

    
    // RESOURCES
    

    if (endpoint === "resources" && method === "GET") {

        let resources = db.resources;

        const type = params.get("type");
        const q = (params.get("q") || "").toLowerCase();

        if (type) {
            resources = resources.filter(r => r.type === type);
        }

        if (q) {
            resources = resources.filter(r =>
                (r.title + " " + r.description + " " + (r.details || ""))
                    .toLowerCase()
                    .includes(q)
            );
        }

        return resources.map(r => getResourceDetails(db, r));
    }

    if (endpoint === "resources" && method === "POST") {

        const owner = findUser(db, body.ownerId);

        if (!owner) throw new Error("Please select a valid profile.");

        const resource = {
            id: createId(db),
            ownerId: Number(body.ownerId),
            type: body.type,
            mode: body.mode,
            title: body.title,
            description: body.description,
            details: body.detail || "",
            createdAt: new Date().toISOString()
        };

        db.resources.push(resource);
        saveDatabase(db);

        return resource;
    }

    

    if (endpoint === "requests" && method === "GET") {
        return db.requests.map(r => {
            const user = findUser(db, r.userId);

            return {
                ...r,
                userName: user?.name || "Unknown member",
                userLocation: user?.location || ""
            };
        });
    }

    if (endpoint === "requests" && method === "POST") {

        const user = findUser(db, body.userId);

        if (!user) throw new Error("Please select a valid profile.");

        const request = {
            id: createId(db),
            userId: Number(body.userId),
            type: body.type,
            title: body.title,
            description: body.description,
            createdAt: new Date().toISOString()
        };

        db.requests.push(request);
        saveDatabase(db);

        return request;
    }

   

    if (endpoint === "matches" && method === "GET") {

        const userId = Number(params.get("userId"));

        const myRequests = db.requests.filter(
            r => Number(r.userId) === userId
        );

        const myResources = db.resources.filter(
            r => Number(r.ownerId) === userId
        );

        const matches = [];

        function getKeywords(title) {
            return title.toLowerCase()
                .split(/[^a-z0-9]+/)
                .filter(word => word.length > 2);
        }

        function hasMatchingKeyword(first, second) {
            const words = getKeywords(first);
            const otherWords = getKeywords(second);

            return words.some(word => otherWords.includes(word));
        }

        
        myRequests.forEach(request => {

            db.resources.forEach(resource => {

                if (
                    resource.type === request.type &&
                    Number(resource.ownerId) !== userId &&
                    hasMatchingKeyword(request.title, resource.title)
                ) {
                    matches.push({
                        direction: "for-your-request",
                        request,
                        resource: getResourceDetails(db, resource)
                    });
                }
            });
        });

        
        myResources.forEach(resource => {

            db.requests.forEach(request => {

                if (
                    resource.type === request.type &&
                    Number(request.userId) !== userId &&
                    hasMatchingKeyword(resource.title, request.title)
                ) {
                    matches.push({
                        direction: "someone-needs-yours",
                        request: {
                            ...request,
                            userName: findUser(db, request.userId)?.name || "Unknown member",
                            userLocation: findUser(db, request.userId)?.location || ""
                        },
                        resource: getResourceDetails(db, resource)
                    });
                }
            });
        });

        return matches;
    }

    
    // BOOKINGS
   

    if (endpoint === "bookings" && method === "GET") {

        const userId = Number(params.get("userId"));

        return db.bookings
            .filter(b => {
                const resource = db.resources.find(
                    r => Number(r.id) === Number(b.resourceId)
                );

                return Number(b.userId) === userId ||
                    Number(resource?.ownerId) === userId;
            })
            .map(b => getBookingDetails(db, b));
    }

    if (endpoint === "bookings" && method === "POST") {

        const resource = db.resources.find(
            r => Number(r.id) === Number(body.resourceId)
        );

        if (!resource) throw new Error("Resource not found.");

        if (Number(resource.ownerId) === Number(body.userId)) {
            throw new Error("You cannot book your own resource.");
        }

        const booking = {
            id: createId(db),
            resourceId: Number(body.resourceId),
            userId: Number(body.userId),
            date: body.date,
            time: body.time,
            note: body.note || "",
            status: "pending",
            reviewed: false,
            createdAt: new Date().toISOString()
        };

        db.bookings.push(booking);
        saveDatabase(db);

        return booking;
    }

    // ======================================
    // BOOKING STATUS
    // ======================================

    if (endpoint.match(/^bookings\/\d+\/status$/) && method === "POST") {

        const id = Number(endpoint.split("/")[1]);

        const booking = db.bookings.find(
            b => Number(b.id) === id
        );

        if (!booking) throw new Error("Booking not found.");

        const resource = db.resources.find(
            r => Number(r.id) === Number(booking.resourceId)
        );

        if (!resource) throw new Error("Resource not found.");

        const status = body.status;

        if (!["completed", "cancelled"].includes(status)) {
            throw new Error("Invalid booking status.");
        }

        if (
            status === "completed" &&
            Number(resource.ownerId) !== Number(body.userId)
        ) {
            throw new Error("Only the resource owner can complete a booking.");
        }

        booking.status = status;

        saveDatabase(db);

        return booking;
    }

    // ======================================
    // REVIEWS
    // ======================================

    if (endpoint === "reviews" && method === "GET") {

        const userId = Number(params.get("userId"));

        return db.reviews
            .filter(review => {

                const booking = db.bookings.find(
                    b => Number(b.id) === Number(review.bookingId)
                );

                const resource = booking
                    ? db.resources.find(
                        r => Number(r.id) === Number(booking.resourceId)
                    )
                    : null;

                return Number(resource?.ownerId) === userId;
            })
            .map(review => {

                const booking = db.bookings.find(
                    b => Number(b.id) === Number(review.bookingId)
                );

                const resource = db.resources.find(
                    r => Number(r.id) === Number(booking?.resourceId)
                );

                const reviewer = findUser(db, review.reviewerId);

                return {
                    ...review,
                    resourceTitle: resource?.title || "Unknown resource",
                    reviewerName: reviewer?.name || "Unknown member"
                };
            });
    }

    if (endpoint === "reviews" && method === "POST") {

        const booking = db.bookings.find(
            b => Number(b.id) === Number(body.bookingId)
        );

        if (!booking) throw new Error("Booking not found.");

        if (booking.status !== "completed") {
            throw new Error("Only completed bookings can be reviewed.");
        }

        if (booking.reviewed) {
            throw new Error("This booking has already been reviewed.");
        }

        if (Number(booking.userId) !== Number(body.reviewerId)) {
            throw new Error("Only the person who booked can leave a review.");
        }

        const review = {
            id: createId(db),
            bookingId: Number(body.bookingId),
            reviewerId: Number(body.reviewerId),
            rating: Number(body.rating),
            comment: body.comment || "",
            createdAt: new Date().toISOString()
        };

        db.reviews.push(review);
        booking.reviewed = true;

        saveDatabase(db);

        return review;
    }

    throw new Error("Unknown operation: " + method + " " + path);
}
