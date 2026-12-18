// Admin dashboard script handling Firebase Auth, Firestore CRUD, and guide step management.
import { initializeApp } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js";
import { getAuth, signInWithEmailAndPassword, signOut, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js";
import { getFirestore, collection, getDocs, addDoc, updateDoc, deleteDoc, doc, serverTimestamp, query, orderBy, limit, getDoc, setDoc } from "https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js";

const loginView = document.getElementById('login-view');
const dashboardView = document.getElementById('dashboard-view');
const authHeader = document.getElementById('auth-header');
const userEmailSpan = document.getElementById('user-email');
const loginForm = document.getElementById('login-form');
const loginError = document.getElementById('login-error');
const logoutBtn = document.getElementById('logout-btn');

let db, auth;

async function initFirebase() {
    try {
        const { firebaseConfig } = await import('./firebase-config.js');
        const app = initializeApp(firebaseConfig);
        auth = getAuth(app);
        db = getFirestore(app);

        onAuthStateChanged(auth, user => {
            if (user) {
                loginView.classList.add('hidden');
                dashboardView.classList.remove('hidden');
                authHeader.classList.remove('hidden');
                userEmailSpan.textContent = user.email;
                loadDashboardData();
            } else {
                loginView.classList.remove('hidden');
                dashboardView.classList.add('hidden');
                authHeader.classList.add('hidden');
            }
        });
    } catch (err) {
        loginError.textContent = "Error: Hindi ma-load ang firebase-config.js. Mangyaring gumawa ng firebase-config.js mula sa firebase-config.example.js.";
        console.error("Firebase init error:", err);
    }
}

initFirebase();

loginForm.addEventListener('submit', async e => {
    e.preventDefault();
    loginError.textContent = '';
    if (!auth) {
        loginError.textContent = "Hindi pa nakakonekta sa Firebase. Suriin ang firebase-config.js.";
        return;
    }
    const email = document.getElementById('login-email').value;
    const password = document.getElementById('login-password').value;
    try {
        await signInWithEmailAndPassword(auth, email, password);
    } catch (err) {
        loginError.textContent = "Mali ang email o password o walang pahintulot.";
    }
});

logoutBtn.addEventListener('click', () => signOut(auth));

// Tab switching
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-content').forEach(c => c.classList.add('hidden'));
        btn.classList.add('active');
        document.getElementById(btn.dataset.target).classList.remove('hidden');
    });
});

// Load Dashboard Data
async function loadDashboardData() {
    if (!db) return;
    loadNumbers();
    loadPatterns();
    loadContacts();
    loadGuides();
    loadChecks();
}

// Scam Numbers (Validated 09XXXXXXXXX or +639XXXXXXXXX, Edit, Deactivate, permanent delete with exact confirm text)
const numberForm = document.getElementById('number-form');
numberForm.addEventListener('submit', async e => {
    e.preventDefault();
    if (!db) return;
    const phone = document.getElementById('num-phone').value.trim();
    const phoneRegex = /^(09\d{9}|\+639\d{9})$/;
    if (!phoneRegex.test(phone)) {
        alert("Maling format ng numero. Kailangan 09XXXXXXXXX o +639XXXXXXXXX.");
        return;
    }
    const note = document.getElementById('num-note').value;
    try {
        await addDoc(collection(db, 'scamNumbers'), {
            phoneNumber: phone,
            note: note,
            isActive: true,
            addedAt: serverTimestamp()
        });
        numberForm.reset();
        loadNumbers();
    } catch (err) {
        alert("Error: " + err.message);
    }
});

async function loadNumbers() {
    if (!db) return;
    const tbody = document.getElementById('numbers-tbody');
    tbody.textContent = '';
    try {
        const snapshot = await getDocs(collection(db, 'scamNumbers'));
        document.getElementById('stat-scams').textContent = snapshot.size;
        snapshot.forEach(d => {
            const data = d.data();
            const tr = document.createElement('tr');

            const td1 = document.createElement('td');
            td1.textContent = data.phoneNumber || '';
            const td2 = document.createElement('td');
            td2.textContent = data.note || '';
            const td3 = document.createElement('td');
            td3.textContent = data.isActive !== false ? 'Aktibo' : 'Hindi Aktibo';
            const td4 = document.createElement('td');
            td4.style.display = 'flex';
            td4.style.gap = '8px';
            td4.style.flexWrap = 'wrap';

            const btn = document.createElement('button');
            btn.className = data.isActive !== false ? 'pink' : 'outline';
            btn.textContent = data.isActive !== false ? 'Deactivate' : 'Activate';
            btn.addEventListener('click', async () => {
                await updateDoc(doc(db, 'scamNumbers', d.id), { isActive: data.isActive === false });
                loadNumbers();
            });
            td4.appendChild(btn);

            const editBtn = document.createElement('button');
            editBtn.className = 'yellow';
            editBtn.textContent = 'Baguhin';
            editBtn.addEventListener('click', async () => {
                const newPhone = prompt("Bagong numero (09XXXXXXXXX o +639XXXXXXXXX):", data.phoneNumber || "");
                if (newPhone === null) return;
                const phoneRegex = /^(09\d{9}|\+639\d{9})$/;
                if (!phoneRegex.test(newPhone.trim())) {
                    alert("Maling format ng numero.");
                    return;
                }
                const newNote = prompt("Bagong nota/deskripsyon:", data.note || "");
                if (newNote !== null) {
                    await updateDoc(doc(db, 'scamNumbers', d.id), { phoneNumber: newPhone.trim(), note: newNote });
                    loadNumbers();
                }
            });
            td4.appendChild(editBtn);

            const delBtn = document.createElement('button');
            delBtn.className = 'pink';
            delBtn.textContent = 'Burahin';
            delBtn.addEventListener('click', async () => {
                const numStr = data.phoneNumber || "09XX";
                if (confirm(`Burahin nang tuluyan ang ${numStr}...? Hindi na ito maibabalik.`)) {
                    await deleteDoc(doc(db, 'scamNumbers', d.id));
                    loadNumbers();
                }
            });
            td4.appendChild(delBtn);

            tr.appendChild(td1);
            tr.appendChild(td2);
            tr.appendChild(td3);
            tr.appendChild(td4);
            tbody.appendChild(tr);
        });
    } catch (err) {
        console.error(err);
    }
}

// Patterns (Edit, I-deactivate / I-activate ulit, Active/Inactive status column, NO delete)
const patternForm = document.getElementById('pattern-form');
patternForm.addEventListener('submit', async e => {
    e.preventDefault();
    if (!db) return;
    try {
        await addDoc(collection(db, 'scamPatterns'), {
            scamTypeCode: document.getElementById('pat-code').value,
            patternType: document.getElementById('pat-type').value,
            patternText: document.getElementById('pat-text').value,
            severity: Number(document.getElementById('pat-severity').value),
            reasonFil: document.getElementById('pat-reason').value,
            isActive: true
        });
        patternForm.reset();
        loadPatterns();
    } catch (err) {
        alert("Error: " + err.message);
    }
});

async function loadPatterns() {
    if (!db) return;
    const tbody = document.getElementById('patterns-tbody');
    tbody.textContent = '';
    try {
        const snapshot = await getDocs(collection(db, 'scamPatterns'));
        snapshot.forEach(d => {
            const data = d.data();
            const tr = document.createElement('tr');

            const td1 = document.createElement('td'); td1.textContent = data.scamTypeCode || '';
            const td2 = document.createElement('td'); td2.textContent = data.patternType || '';
            const td3 = document.createElement('td'); td3.textContent = data.patternText || '';
            const td4 = document.createElement('td'); td4.textContent = data.severity || '';
            const td5 = document.createElement('td'); td5.textContent = data.isActive !== false ? 'Aktibo' : 'Hindi Aktibo';
            const td6 = document.createElement('td');
            td6.style.display = 'flex';
            td6.style.gap = '8px';
            td6.style.flexWrap = 'wrap';

            const isActive = data.isActive !== false;
            const toggleBtn = document.createElement('button');
            toggleBtn.className = isActive ? 'pink' : 'outline';
            toggleBtn.textContent = isActive ? 'I-deactivate' : 'I-activate ulit';
            toggleBtn.addEventListener('click', async () => {
                if (confirm(isActive ? "I-deactivate ang pattern na ito?" : "I-activate ulit ang pattern na ito?")) {
                    await updateDoc(doc(db, 'scamPatterns', d.id), { isActive: !isActive });
                    loadPatterns();
                }
            });
            td6.appendChild(toggleBtn);

            const editBtn = document.createElement('button');
            editBtn.className = 'yellow';
            editBtn.textContent = 'Baguhin';
            editBtn.addEventListener('click', async () => {
                const newText = prompt("Bagong pattern text:", data.patternText || "");
                const newReason = prompt("Bagong dahilan sa Filipino:", data.reasonFil || "");
                const newSeverity = prompt("Bagong severity (1-3):", data.severity || 3);
                if (newText !== null && newReason !== null) {
                    await updateDoc(doc(db, 'scamPatterns', d.id), {
                        patternText: newText,
                        reasonFil: newReason,
                        severity: Number(newSeverity) || 3
                    });
                    loadPatterns();
                }
            });
            td6.appendChild(editBtn);

            tr.appendChild(td1); tr.appendChild(td2); tr.appendChild(td3); tr.appendChild(td4); tr.appendChild(td5); tr.appendChild(td6);
            tbody.appendChild(tr);
        });
    } catch (err) {
        console.error(err);
    }
}

// Official Contacts (Edit, I-deactivate / I-activate ulit, Active/Inactive status column, NO delete)
const contactForm = document.getElementById('contact-form');
contactForm.addEventListener('submit', async e => {
    e.preventDefault();
    if (!db) return;
    try {
        await addDoc(collection(db, 'officialContacts'), {
            name: document.getElementById('con-name').value,
            category: document.getElementById('con-category').value,
            phoneNumber: document.getElementById('con-phone').value,
            sourceUrl: document.getElementById('con-url').value,
            isVerified: false,
            isActive: true
        });
        contactForm.reset();
        loadContacts();
    } catch (err) {
        alert("Error: " + err.message);
    }
});

async function loadContacts() {
    if (!db) return;
    const tbody = document.getElementById('contacts-tbody');
    tbody.textContent = '';
    try {
        const snapshot = await getDocs(collection(db, 'officialContacts'));
        snapshot.forEach(d => {
            const data = d.data();
            const tr = document.createElement('tr');

            const td1 = document.createElement('td'); td1.textContent = data.name || '';
            const td2 = document.createElement('td'); td2.textContent = data.category || '';
            const td3 = document.createElement('td'); td3.textContent = data.phoneNumber || '';
            const td4 = document.createElement('td'); td4.textContent = data.isActive !== false ? 'Aktibo' : 'Hindi Aktibo';
            const td5 = document.createElement('td');
            td5.style.display = 'flex';
            td5.style.gap = '8px';
            td5.style.flexWrap = 'wrap';

            const isActive = data.isActive !== false;
            const toggleBtn = document.createElement('button');
            toggleBtn.className = isActive ? 'pink' : 'outline';
            toggleBtn.textContent = isActive ? 'I-deactivate' : 'I-activate ulit';
            toggleBtn.addEventListener('click', async () => {
                if (confirm(isActive ? "I-deactivate ang contact na ito?" : "I-activate ulit ang contact na ito?")) {
                    await updateDoc(doc(db, 'officialContacts', d.id), { isActive: !isActive });
                    loadContacts();
                }
            });
            td5.appendChild(toggleBtn);

            const editBtn = document.createElement('button');
            editBtn.className = 'yellow';
            editBtn.textContent = 'Baguhin';
            editBtn.addEventListener('click', async () => {
                const newName = prompt("Bagong pangalan:", data.name || "");
                const newPhone = prompt("Bagong numero:", data.phoneNumber || "");
                const newUrl = prompt("Bagong source URL:", data.sourceUrl || "");
                if (newName !== null && newPhone !== null) {
                    await updateDoc(doc(db, 'officialContacts', d.id), {
                        name: newName,
                        phoneNumber: newPhone,
                        sourceUrl: newUrl || ""
                    });
                    loadContacts();
                }
            });
            td5.appendChild(editBtn);

            tr.appendChild(td1); tr.appendChild(td2); tr.appendChild(td3); tr.appendChild(td4); tr.appendChild(td5);
            tbody.appendChild(tr);
        });
    } catch (err) {
        console.error(err);
    }
}

// Guides (Mga Hakbang) Tab Management
let currentGuideType = 'report';
let currentGuideData = { footerNote: '', steps: [] };

document.querySelectorAll('.guide-type-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.guide-type-btn').forEach(b => {
            b.classList.remove('active', 'yellow');
            b.classList.add('outline');
        });
        btn.classList.remove('outline');
        btn.classList.add('active', 'yellow');
        currentGuideType = btn.dataset.type;
        loadGuides();
    });
});

async function loadGuides() {
    if (!db) return;
    const container = document.getElementById('guides-container');
    container.textContent = '';
    const footerInput = document.getElementById('guide-footer-input');

    try {
        const docRef = doc(db, 'guides', currentGuideType);
        const docSnap = await getDoc(docRef);
        if (docSnap.exists()) {
            currentGuideData = docSnap.data();
            footerInput.value = currentGuideData.footerNote || '';
            const steps = currentGuideData.steps || [];

            steps.forEach((step, index) => {
                const stepCard = document.createElement('div');
                stepCard.className = 'card';
                stepCard.style.marginBottom = '12px';

                const stepTitle = document.createElement('h4');
                stepTitle.textContent = `Hakbang ${step.stepNo || (index + 1)}`;

                const stepText = document.createElement('p');
                stepText.textContent = step.instruction || '';

                const stepUrl = document.createElement('p');
                stepUrl.textContent = step.sourceUrl ? `Source: ${step.sourceUrl}` : '';
                stepUrl.style.fontSize = '14px';
                stepUrl.style.color = 'var(--gabay-muted)';

                const btnRow = document.createElement('div');
                btnRow.className = 'flex';
                btnRow.style.marginTop = '8px';

                // Edit step
                const editStepBtn = document.createElement('button');
                editStepBtn.className = 'yellow';
                editStepBtn.textContent = 'Baguhin';
                editStepBtn.addEventListener('click', async () => {
                    const newText = prompt("Bagong tagubilin (max 300 chars):", step.instruction || "");
                    if (newText === null) return;
                    if (newText.trim() === '') {
                        alert("Hindi pwedeng blangko ang tagubilin.");
                        return;
                    }
                    if (newText.length > 300) {
                        alert("Lumagpas sa 300 characters ang tagubilin.");
                        return;
                    }
                    const newUrl = prompt("Bagong source URL (opsyonal, dapat nagsisimula sa https://):", step.sourceUrl || "");
                    if (newUrl !== null && newUrl.trim() !== '' && !newUrl.trim().startsWith('https://')) {
                        alert("Ang source URL ay dapat magsimula sa https://");
                        return;
                    }

                    steps[index] = {
                        stepNo: index + 1,
                        instruction: newText.trim(),
                        sourceUrl: newUrl ? newUrl.trim() : ''
                    };
                    await updateDoc(docRef, { steps: steps });
                    loadGuides();
                });
                btnRow.appendChild(editStepBtn);

                // Delete step
                const delStepBtn = document.createElement('button');
                delStepBtn.className = 'pink';
                delStepBtn.textContent = 'Burahin';
                delStepBtn.addEventListener('click', async () => {
                    if (confirm("Burahin ang hakbang na ito?")) {
                        steps.splice(index, 1);
                        steps.forEach((s, idx) => s.stepNo = idx + 1);
                        await updateDoc(docRef, { steps: steps });
                        loadGuides();
                    }
                });
                btnRow.appendChild(delStepBtn);

                // Move Up
                if (index > 0) {
                    const upBtn = document.createElement('button');
                    upBtn.className = 'outline';
                    upBtn.textContent = 'Umakyat (Move Up)';
                    upBtn.addEventListener('click', async () => {
                        const temp = steps[index];
                        steps[index] = steps[index - 1];
                        steps[index - 1] = temp;
                        steps.forEach((s, idx) => s.stepNo = idx + 1);
                        await updateDoc(docRef, { steps: steps });
                        loadGuides();
                    });
                    btnRow.appendChild(upBtn);
                }

                // Move Down
                if (index < steps.length - 1) {
                    const downBtn = document.createElement('button');
                    downBtn.className = 'outline';
                    downBtn.textContent = 'Bumaba (Move Down)';
                    downBtn.addEventListener('click', async () => {
                        const temp = steps[index];
                        steps[index] = steps[index + 1];
                        steps[index + 1] = temp;
                        steps.forEach((s, idx) => s.stepNo = idx + 1);
                        await updateDoc(docRef, { steps: steps });
                        loadGuides();
                    });
                    btnRow.appendChild(downBtn);
                }

                stepCard.appendChild(stepTitle);
                stepCard.appendChild(stepText);
                if (step.sourceUrl) stepCard.appendChild(stepUrl);
                stepCard.appendChild(btnRow);
                container.appendChild(stepCard);
            });
        } else {
            footerInput.value = '';
        }
    } catch (err) {
        console.error(err);
    }
}

// Save footer note
document.getElementById('save-footer-btn').addEventListener('click', async () => {
    if (!db) return;
    const footerText = document.getElementById('guide-footer-input').value;
    try {
        const docRef = doc(db, 'guides', currentGuideType);
        await updateDoc(docRef, { footerNote: footerText });
        alert("Nai-save ang footer note!");
    } catch (err) {
        alert("Error: " + err.message);
    }
});

// Add step
const stepForm = document.getElementById('step-form');
stepForm.addEventListener('submit', async e => {
    e.preventDefault();
    if (!db) return;
    const instruction = document.getElementById('step-instruction').value.trim();
    const sourceUrl = document.getElementById('step-url').value.trim();

    if (!instruction) {
        alert("Hindi pwedeng blangko ang tagubilin.");
        return;
    }
    if (instruction.length > 300) {
        alert("Lumagpas sa 300 characters ang tagubilin.");
        return;
    }
    if (sourceUrl && !sourceUrl.startsWith('https://')) {
        alert("Ang source URL ay dapat magsimula sa https://");
        return;
    }

    try {
        const docRef = doc(db, 'guides', currentGuideType);
        const docSnap = await getDoc(docRef);
        let steps = [];
        if (docSnap.exists()) {
            steps = docSnap.data().steps || [];
        }
        steps.push({
            stepNo: steps.length + 1,
            instruction: instruction,
            sourceUrl: sourceUrl
        });
        steps.forEach((s, idx) => s.stepNo = idx + 1);

        if (docSnap.exists()) {
            await updateDoc(docRef, { steps: steps });
        } else {
            await setDoc(docRef, { title: currentGuideType === 'report' ? 'Paano Mag-report ng Scam' : 'Paano Mag-block ng Numero', footerNote: '', steps: steps });
        }

        stepForm.reset();
        loadGuides();
    } catch (err) {
        alert("Error: " + err.message);
    }
});

// Recent Checks & Today count
async function loadChecks() {
    if (!db) return;
    const tbody = document.getElementById('checks-tbody');
    tbody.textContent = '';
    try {
        const q = query(collection(db, 'checkCounts'), orderBy('checkedAt', 'desc'), limit(50));
        const snapshot = await getDocs(q);
        let todayCount = 0;
        const now = new Date();

        snapshot.forEach(d => {
            const data = d.data();
            const tr = document.createElement('tr');

            const td1 = document.createElement('td'); td1.textContent = data.checkType || '';
            const td2 = document.createElement('td'); td2.textContent = data.result || '';
            const td3 = document.createElement('td');

            let timeStr = '';
            if (data.checkedAt && data.checkedAt.toDate) {
                const date = data.checkedAt.toJSON ? data.checkedAt.toDate() : new Date();
                timeStr = date.toLocaleString();
                if (date.toDateString() === now.toDateString()) {
                    todayCount++;
                }
            }
            td3.textContent = timeStr;

            tr.appendChild(td1); tr.appendChild(td2); tr.appendChild(td3);
            tbody.previousElementSibling ? tbody.appendChild(tr) : tbody.appendChild(tr);
        });
        document.getElementById('stat-today').textContent = todayCount;
    } catch (err) {
        console.error(err);
    }
}
