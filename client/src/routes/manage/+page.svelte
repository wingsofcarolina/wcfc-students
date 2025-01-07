<script>
	import { onMount } from 'svelte';
  import { user } from '$lib/store.js'
  import Tabs from "$lib/components/Tabs.svelte";
  import StudentTab from "$lib/components/StudentTab.svelte";
  import InstructorTab from "$lib/components/InstructorTab.svelte";
  import IncompleteTab from "$lib/components/IncompleteTab.svelte";
  import ActivityTab from "$lib/components/ActivityTab.svelte";
  import UploadedTab from "$lib/components/UploadedTab.svelte";
  import ReportsTab from '$lib/components/ReportsTab.svelte';
  
  onMount(async () => {
    if ( $user && $user.admin != true ) goto('/');
  });

      // List of tab items with labels, values and assigned components
  let items = [
    { label: "Students",
		 value: 1,
		 component: StudentTab
	},
    { label: "Incomplete",
		 value: 2,
		 component: IncompleteTab
	},
    { label: "Active",
		 value: 3,
		 component: ActivityTab
	},
    { label: "Instructors",
		 value: 4,
		 component: InstructorTab
	},
    { label: "Uploaded",
		 value: 5,
		 component: UploadedTab
	},
    { label: "Reports",
            value: 6,
            component: ReportsTab
    }
  ];
</script>

<Tabs {items} />