import { user } from './store.js'

export async function getUser() {
    const response = await fetch('/api/user', {
        withCredentials: true,
    });
    if (response.ok) {
        const json = await response.json();
        user.set(json);
    } else {
        user.set(null);
    }
}
