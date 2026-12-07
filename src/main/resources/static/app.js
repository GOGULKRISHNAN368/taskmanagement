const state = {
    users: [],
    tasks: [],
    editingUserId: null,
    editingTaskId: null
};

const elements = {
    alert: document.querySelector('#alert'),
    connectionStatus: document.querySelector('#connection-status'),
    userCount: document.querySelector('#user-count'),
    taskCount: document.querySelector('#task-count'),
    progressCount: document.querySelector('#progress-count'),
    completedCount: document.querySelector('#completed-count'),
    userForm: document.querySelector('#user-form'),
    userName: document.querySelector('#user-name'),
    userEmail: document.querySelector('#user-email'),
    userPasswordField: document.querySelector('#user-password-field'),
    userPassword: document.querySelector('#user-password'),
    userPasswordToggle: document.querySelector('#user-password-toggle'),
    userSubmit: document.querySelector('#user-submit'),
    userCancel: document.querySelector('#user-cancel'),
    userFormTitle: document.querySelector('#user-form-title'),
    userTableBody: document.querySelector('#user-table-body'),
    userEmpty: document.querySelector('#user-empty'),
    userResultCount: document.querySelector('#user-result-count'),
    taskForm: document.querySelector('#task-form'),
    taskTitle: document.querySelector('#task-title'),
    taskDescription: document.querySelector('#task-description'),
    taskPriority: document.querySelector('#task-priority'),
    taskDueDate: document.querySelector('#task-due-date'),
    taskUser: document.querySelector('#task-user'),
    taskSubmit: document.querySelector('#task-submit'),
    taskCancel: document.querySelector('#task-cancel'),
    taskFormTitle: document.querySelector('#task-form-title'),
    taskFormNote: document.querySelector('#task-form-note'),
    taskTableBody: document.querySelector('#task-table-body'),
    taskEmpty: document.querySelector('#task-empty'),
    taskResultCount: document.querySelector('#task-result-count'),
    filterUser: document.querySelector('#filter-user'),
    filterStatus: document.querySelector('#filter-status'),
    filterPriority: document.querySelector('#filter-priority'),
    filterDueDate: document.querySelector('#filter-due-date'),
    previousDay: document.querySelector('#previous-day'),
    nextDay: document.querySelector('#next-day'),
    todayDay: document.querySelector('#today-day'),
    viewDay: document.querySelector('#view-day'),
    clearDay: document.querySelector('#clear-day')
};

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
        ...options
    });
    const text = await response.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = text;
        }
    }
    if (!response.ok) {
        const validation = data?.errors ? ` ${Object.values(data.errors).join(' ')}` : '';
        throw new Error((data?.message || `Request failed (${response.status})`) + validation);
    }
    return data;
}

function showAlert(message, type = 'success') {
    elements.alert.textContent = message;
    elements.alert.className = `alert ${type}`;
    elements.alert.hidden = false;
    window.clearTimeout(showAlert.timeout);
    showAlert.timeout = window.setTimeout(() => { elements.alert.hidden = true; }, 4200);
}

function escapeHtml(value) {
    return String(value ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

function labelize(value) {
    return String(value || '').toLowerCase().replaceAll('_', ' ')
        .replace(/(^|\s)\S/g, letter => letter.toUpperCase());
}

function statusClass(status) {
    return status === 'COMPLETED' ? 'badge-completed' : status === 'IN_PROGRESS' ? 'badge-progress' : 'badge-pending';
}

function priorityClass(priority) {
    return priority === 'HIGH' ? 'badge-high' : priority === 'LOW' ? 'badge-low' : 'badge-medium';
}

function renderUserOptions() {
    const currentTaskUser = elements.taskUser.value;
    const currentFilterUser = elements.filterUser.value;
    const options = state.users.map(user => `<option value="${user.id}">${escapeHtml(user.name)} · ${escapeHtml(user.email)}</option>`).join('');
    elements.taskUser.innerHTML = `<option value="">Select a user</option>${options}`;
    elements.filterUser.innerHTML = `<option value="">All users</option>${options}`;
    if (state.users.some(user => String(user.id) === currentTaskUser)) elements.taskUser.value = currentTaskUser;
    if (state.users.some(user => String(user.id) === currentFilterUser)) elements.filterUser.value = currentFilterUser;
}

function renderUsers() {
    elements.userCount.textContent = state.users.length;
    elements.userResultCount.textContent = `${state.users.length} ${state.users.length === 1 ? 'user' : 'users'}`;
    elements.userEmpty.hidden = state.users.length > 0;
    elements.userTableBody.innerHTML = state.users.map(user => `
        <tr>
            <td><strong class="owner-name">${escapeHtml(user.name)}</strong></td>
            <td>${escapeHtml(user.email)}</td>
            <td><span class="owner-id">#${user.id}</span></td>
            <td>
                <div class="row-actions">
                    <button class="button button-secondary button-small" data-action="edit-user" data-id="${user.id}">Edit</button>
                    <button class="button button-danger button-small" data-action="delete-user" data-id="${user.id}">Delete</button>
                </div>
            </td>
        </tr>
    `).join('');
}

function filteredTasks() {
    return state.tasks.filter(task => {
        const userMatch = !elements.filterUser.value || String(task.userId) === elements.filterUser.value;
        const statusMatch = !elements.filterStatus.value || task.status === elements.filterStatus.value;
        const priorityMatch = !elements.filterPriority.value || task.priority === elements.filterPriority.value;
        const dueDateMatch = !elements.filterDueDate.value || task.dueDate === elements.filterDueDate.value;
        return userMatch && statusMatch && priorityMatch && dueDateMatch;
    });
}

function toIsoDate(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

function todayAsIsoDate() {
    return toIsoDate(new Date());
}

function selectedDayOrToday() {
    return elements.filterDueDate.value || todayAsIsoDate();
}

function setSelectedDay(date) {
    elements.filterDueDate.value = date;
    loadTasks().catch(error => showAlert(error.message, 'error'));
}

function moveSelectedDay(days) {
    const date = new Date(`${selectedDayOrToday()}T00:00:00`);
    date.setDate(date.getDate() + days);
    setSelectedDay(toIsoDate(date));
}

function userName(userId) {
    return state.users.find(user => user.id === userId)?.name || `User #${userId}`;
}

function renderTasks() {
    const tasks = filteredTasks();
    elements.taskCount.textContent = state.tasks.length;
    elements.progressCount.textContent = state.tasks.filter(task => task.status === 'IN_PROGRESS').length;
    elements.completedCount.textContent = state.tasks.filter(task => task.status === 'COMPLETED').length;
    elements.taskResultCount.textContent = `${tasks.length} ${tasks.length === 1 ? 'result' : 'results'}`;
    elements.taskEmpty.hidden = tasks.length > 0;
    elements.taskTableBody.innerHTML = tasks.map(task => `
        <tr>
            <td>
                <strong class="task-name">${escapeHtml(task.title)}</strong>
                ${task.description ? `<div class="task-description">${escapeHtml(task.description)}</div>` : ''}
            </td>
            <td><span class="owner-id">#${task.id}</span></td>
            <td><span class="owner-name">${escapeHtml(userName(task.userId))}</span><br><span class="owner-id">#${task.userId}</span></td>
            <td>
                <select class="inline-control ${statusClass(task.status)}" data-action="update-status" data-id="${task.id}" aria-label="Update status">
                    ${['PENDING', 'IN_PROGRESS', 'COMPLETED'].map(status => `<option value="${status}" ${task.status === status ? 'selected' : ''}>${labelize(status)}</option>`).join('')}
                </select>
            </td>
            <td>
                <select class="inline-control ${priorityClass(task.priority)}" data-action="update-priority" data-id="${task.id}" aria-label="Update priority">
                    ${['LOW', 'MEDIUM', 'HIGH'].map(priority => `<option value="${priority}" ${task.priority === priority ? 'selected' : ''}>${labelize(priority)}</option>`).join('')}
                </select>
            </td>
            <td><span class="date-value">${task.dueDate || 'No due date'}</span></td>
            <td>
                <div class="row-actions">
                    <button class="button button-secondary button-small" data-action="edit-task" data-id="${task.id}">Edit</button>
                    <button class="button button-danger button-small" data-action="delete-task" data-id="${task.id}">Delete</button>
                </div>
            </td>
        </tr>
    `).join('');
}

async function loadUsers() {
    state.users = await request('/api/users');
    renderUserOptions();
    renderUsers();
}

async function loadTasks() {
    const dueDate = elements.filterDueDate.value;
    const endpoint = dueDate
        ? `/api/tasks?dueDate=${encodeURIComponent(dueDate)}`
        : '/api/tasks';
    state.tasks = await request(endpoint);
    renderTasks();
}

function resetUserForm() {
    state.editingUserId = null;
    elements.userForm.reset();
    elements.userPasswordField.hidden = false;
    elements.userPassword.disabled = false;
    elements.userPassword.required = true;
    setPasswordVisibility(false);
    elements.userFormTitle.textContent = 'Create user';
    elements.userSubmit.textContent = 'Create user';
    elements.userCancel.hidden = true;
}

function startUserEdit(userId) {
    const user = state.users.find(item => item.id === userId);
    if (!user) return;
    state.editingUserId = userId;
    elements.userName.value = user.name;
    elements.userEmail.value = user.email;
    elements.userPasswordField.hidden = true;
    elements.userPassword.disabled = true;
    elements.userPassword.required = false;
    setPasswordVisibility(false);
    elements.userFormTitle.textContent = 'Edit user';
    elements.userSubmit.textContent = 'Save changes';
    elements.userCancel.hidden = false;
    elements.userName.focus();
}

function setPasswordVisibility(visible) {
    elements.userPassword.type = visible ? 'text' : 'password';
    elements.userPasswordToggle.textContent = visible ? 'Hide' : 'Show';
    elements.userPasswordToggle.setAttribute('aria-label', visible ? 'Hide password' : 'Show password');
}

function resetTaskForm() {
    state.editingTaskId = null;
    elements.taskForm.reset();
    elements.taskPriority.value = 'MEDIUM';
    elements.taskFormTitle.textContent = 'Create task';
    elements.taskFormNote.textContent = 'Add a new piece of work to the workspace.';
    elements.taskSubmit.textContent = 'Create task';
    elements.taskCancel.hidden = true;
}

function startTaskEdit(taskId) {
    const task = state.tasks.find(item => item.id === taskId);
    if (!task) return;
    state.editingTaskId = taskId;
    elements.taskTitle.value = task.title;
    elements.taskDescription.value = task.description || '';
    elements.taskPriority.value = task.priority;
    elements.taskDueDate.value = task.dueDate || '';
    elements.taskUser.value = String(task.userId);
    elements.taskFormTitle.textContent = 'Edit task';
    elements.taskFormNote.textContent = 'Update the task details, then save your changes.';
    elements.taskSubmit.textContent = 'Save changes';
    elements.taskCancel.hidden = false;
    elements.taskTitle.focus();
}

async function refreshAll() {
    try {
        await loadUsers();
        await loadTasks();
        elements.connectionStatus.textContent = 'Connected to API';
    } catch (error) {
        elements.connectionStatus.textContent = 'API unavailable';
        showAlert(error.message, 'error');
    }
}

elements.userForm.addEventListener('submit', async event => {
    event.preventDefault();
    const payload = { name: elements.userName.value.trim(), email: elements.userEmail.value.trim() };
    try {
        if (state.editingUserId) {
            await request(`/api/users/${state.editingUserId}`, { method: 'PUT', body: JSON.stringify(payload) });
            showAlert('User updated successfully.');
        } else {
            await request('/api/users', {
                method: 'POST',
                body: JSON.stringify({ ...payload, password: elements.userPassword.value })
            });
            showAlert('User created successfully.');
        }
        resetUserForm();
        await refreshAll();
    } catch (error) { showAlert(error.message, 'error'); }
});

elements.taskForm.addEventListener('submit', async event => {
    event.preventDefault();
    const payload = {
        title: elements.taskTitle.value.trim(),
        description: elements.taskDescription.value.trim() || null,
        priority: elements.taskPriority.value,
        dueDate: elements.taskDueDate.value || null,
        userId: Number(elements.taskUser.value)
    };
    try {
        if (state.editingTaskId) {
            await request(`/api/tasks/${state.editingTaskId}`, {
                method: 'PUT',
                body: JSON.stringify({ title: payload.title, description: payload.description, dueDate: payload.dueDate })
            });
            showAlert('Task updated successfully.');
        } else {
            await request('/api/tasks', { method: 'POST', body: JSON.stringify(payload) });
            showAlert('Task created successfully.');
        }
        resetTaskForm();
        await loadTasks();
    } catch (error) { showAlert(error.message, 'error'); }
});

elements.userTableBody.addEventListener('click', async event => {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const userId = Number(button.dataset.id);
    if (button.dataset.action === 'edit-user') startUserEdit(userId);
    if (button.dataset.action === 'delete-user' && window.confirm('Delete this user? Tasks must be removed first.')) {
        try {
            await request(`/api/users/${userId}`, { method: 'DELETE' });
            showAlert('User deleted successfully.');
            resetUserForm();
            await refreshAll();
        } catch (error) { showAlert(error.message, 'error'); }
    }
});

elements.taskTableBody.addEventListener('click', event => {
    const button = event.target.closest('[data-action]');
    if (!button) return;
    const taskId = Number(button.dataset.id);
    if (button.dataset.action === 'edit-task') startTaskEdit(taskId);
    if (button.dataset.action === 'delete-task') deleteTask(taskId);
});

elements.taskTableBody.addEventListener('change', async event => {
    const control = event.target.closest('[data-action]');
    if (!control) return;
    const taskId = Number(control.dataset.id);
    const action = control.dataset.action;
    try {
        if (action === 'update-status') {
            await request(`/api/tasks/${taskId}/status`, { method: 'PATCH', body: JSON.stringify({ status: control.value }) });
            showAlert('Task status updated.');
        }
        if (action === 'update-priority') {
            await request(`/api/tasks/${taskId}/priority`, { method: 'PATCH', body: JSON.stringify({ priority: control.value }) });
            showAlert('Task priority updated.');
        }
        await loadTasks();
    } catch (error) { showAlert(error.message, 'error'); await loadTasks(); }
});

async function deleteTask(taskId) {
    if (!window.confirm('Delete this task?')) return;
    try {
        await request(`/api/tasks/${taskId}`, { method: 'DELETE' });
        showAlert('Task deleted successfully.');
        if (state.editingTaskId === taskId) resetTaskForm();
        await loadTasks();
    } catch (error) { showAlert(error.message, 'error'); }
}

elements.userCancel.addEventListener('click', resetUserForm);
elements.userPasswordToggle.addEventListener('click', () => {
    setPasswordVisibility(elements.userPassword.type === 'password');
});
elements.taskCancel.addEventListener('click', resetTaskForm);
elements.filterUser.addEventListener('change', renderTasks);
elements.filterStatus.addEventListener('change', renderTasks);
elements.filterPriority.addEventListener('change', renderTasks);
elements.filterDueDate.addEventListener('change', () => loadTasks().catch(error => showAlert(error.message, 'error')));
elements.previousDay.addEventListener('click', () => moveSelectedDay(-1));
elements.nextDay.addEventListener('click', () => moveSelectedDay(1));
elements.todayDay.addEventListener('click', () => setSelectedDay(todayAsIsoDate()));
elements.viewDay.addEventListener('click', () => loadTasks().catch(error => showAlert(error.message, 'error')));
elements.clearDay.addEventListener('click', () => {
    elements.filterDueDate.value = '';
    loadTasks().catch(error => showAlert(error.message, 'error'));
});
document.querySelector('#refresh-all').addEventListener('click', refreshAll);

document.querySelectorAll('.tab').forEach(tab => {
    tab.addEventListener('click', () => {
        document.querySelectorAll('.tab').forEach(item => item.classList.remove('active'));
        document.querySelectorAll('.view').forEach(view => view.classList.remove('active-view'));
        tab.classList.add('active');
        document.querySelector(`#${tab.dataset.view}`).classList.add('active-view');
    });
});

refreshAll();
