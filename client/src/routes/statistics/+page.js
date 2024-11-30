import { getUser } from '$lib/common.js'

export const ssr = false

export const load = async () => {
    getUser();
};