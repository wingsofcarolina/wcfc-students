<script>
    import { onMount } from "svelte";
    import { user } from '$lib/store.js'
    import { goto } from "$app/navigation";

    export const prerender = true;

    let students = null;
    let statistics = null;

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        if ($user) {
            goto('/students');
        } else {
            goto('/statistics');
        }
    });
</script>
