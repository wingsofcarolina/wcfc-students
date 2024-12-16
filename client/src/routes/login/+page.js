import { getUser } from '$lib/common.js'

export const ssr = false
export const prerender = true;

export const load = async () => {
    getUser();
};