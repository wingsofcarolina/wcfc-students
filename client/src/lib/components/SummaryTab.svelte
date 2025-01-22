<script>
    import { onMount } from "svelte";
	import { notifier } from '@beyonk/svelte-notifications';
    // https://github.com/svelte-plugins/tooltips
    import { Tooltip } from "@svelte-plugins/tooltips";

    let summary = null;

    // When this page is mounted set the global server
    // value, get a question, and then also get the
    // currently active user (or "Anonymous" if nobody
    // is logged in).
    onMount(async () => {
        getSummary();
    });

    const getSummary = async () => {
        const response = await fetch("/api/stat/summary", {
            method: "get",
            withCredentials: true,
            headers: {
                Accept: "application/json",
            },
        });
        if (!response.ok) {
            if (response.status == 401) {
                console.log("User not authenticated, redirecting to login");
                goto("login");
            } else {
                notifier.danger("Retrieve of summary failed.");
            }
        } else {
            summary = await response.json();
        }
    };
</script>

<div class="presentation">
    {#if summary}
        <div class=start>Earliest entry : {new Date(summary.startDate).toLocaleDateString("en-US")}</div>

        <table>
            <tbody>
                <tr><td class=label>Number of students</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Total number of students recorded' position='left'>
                            {summary.count}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Number of did not finish</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Count of students who terminated their training' position='left'>
                            {summary.withdrewCount}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Number of certificates</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Number of private certificates earned' position='left'>
                            {summary.certificateCount}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Average number of flights</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Average number of flights for students who passed checkrides' position='left'>
                            {summary.averageFlights.toFixed(1)}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Min - Max number of flights</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Minimum and maximum number of flights for students who passed checkrides' position='left'>
                            {summary.minFlights.toFixed(1)} -- {summary.maxFlights.toFixed(1)}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Average hours to solo</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Average hours to solo for students who have soloed' position='left'>
                            {summary.soloAverage.toFixed(1)}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Min -- Max hours to solo</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Minimum and maximum hours to solo for students who have soloed' position='left'>
                            {summary.minSoloHours.toFixed(1)} -- {summary.maxSoloHours.toFixed(1)}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Average hours to certificate</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Average hours to private certificate for students who have passed checirides' position='left'>
                            {summary.certificateAverage.toFixed(1)}
                        </Tooltip>
                    </td>
                </tr>
                <tr><td class=label>Min -- Max hours to certificate</td>
                    <td class=stat>
                        <Tooltip theme='custom' content='Minimum and maximum hours to private certificate for students who have passed checkrides' position='left'>
                            {summary.minCertificateHours.toFixed(1)} -- {summary.maxCertificateHours.toFixed(1)}
                        </Tooltip>
                    </td>
                </tr>
            </tbody>
        </table>
    {/if}
</div>

<style>
    td {
        padding-right: 10px;
    }
    .stat {
        font-weight: bold;
    }
    .start {
        font-size: 1.2em;
        font-weight: bold;
    }
    :global(.tooltip.custom) {
    --tooltip-background-color: teal;
    --tooltip-box-shadow: 0 1px 8px rgba(0, 128, 128, 0.452);
    --tooltip-offset-x: 12px;
    --tooltip-position: right;
  }
</style>