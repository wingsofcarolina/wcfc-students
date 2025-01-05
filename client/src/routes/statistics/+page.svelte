<script>
    import { onMount } from "svelte";
    import { notifier } from '@beyonk/svelte-notifications'
    import { goto } from "$app/navigation";
    import Tabs from "$lib/components/Tabs.svelte";
    import SummaryTab from "$lib/components/SummaryTab.svelte";
    import SoloSummaryTab from "$lib/components/SoloSummaryTab.svelte";
	import CertificateSummaryTab from "$lib/components/CertificateSummaryTab.svelte";

    // List of tab items with labels, values and assigned components
    let items = [
    { label: "Summary",
            value: 1,
            component: SummaryTab
    },
    { label: "Solo Hours",
            value: 2,
            component: SoloSummaryTab
    },
    { label: "Certificate Hours",
            value: 3,
            component: CertificateSummaryTab
    }
    ];
</script>

<svelte:head>
    <title>WCFC Student Statistics</title>
</svelte:head>

<Tabs {items} />

