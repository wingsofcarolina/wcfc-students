<script>
    import { onMount } from "svelte";
    import { goto } from "$app/navigation";
    import { notifier } from '@beyonk/svelte-notifications'
    import { user } from '$lib/store.js'
    import Tabs from "$lib/components/Tabs.svelte";
    import StudentTab from "$lib/components/StudentTab.svelte";
    import InstructorTab from "$lib/components/InstructorTab.svelte";

    onMount(async () => {
        if ( $user && $user.admin != true ) goto('/');
    });

      // List of tab items with labels, values and assigned components
  let items = [
    { label: "Students",
		 value: 1,
		 component: StudentTab
	},
    { label: "Instructors",
		 value: 2,
		 component: InstructorTab
	}
  ];
</script>

<Tabs {items} />