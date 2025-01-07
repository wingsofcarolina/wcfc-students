<script>
	import Switch from '$lib/components/Switch.svelte'

    let { admin = false, activeSwitch = true, students, wcfcId = $bindable() } = $props();

    let activeOnly = $state('on');

</script>

{#if activeSwitch === true}
    <div>
        <Switch bind:value={activeOnly} label="Active Students Only" fontSize={24} design="slider" />
    </div>
{/if}
<table>
    <tbody>
        <tr>
            <th colspan=2>&nbsp;</th>
            <th>Start</th><th colspan=2>Solo</th><th colspan=2>Checkride</th>
        </tr>
        <tr>
            <th>Name</th><th>Member</th>
            <th>Date</th><th>Date</th><th>Hours</th><th>Date</th><th>Hours</th>
            <th>&nbsp;</th>
        </tr>
        {#each students as student}
            {#if (activeOnly === 'off' || student.active === true) &&
                (student.completed === false) &&
                (student.uploaded === false)
            }
                <tr class="type">
                    <td class="label">{student.lastName}, {student.firstName}</td>
                    <td>{student.wcfcId}</td>
                    {#if student.startDate == null}
                        <td>------</td>
                        <td>------</td>
                    {:else}
                        <td>{new Date(student.startDate).toLocaleDateString("en-US")}</td>
                    {/if}
                    {#if student.soloDate == null}
                        <td>------</td>
                        <td>------</td>
                    {:else}
                        <td>{new Date(student.soloDate).toLocaleDateString("en-US")}</td>
                        <td>{student.soloHours.toFixed(1)}</td>
                    {/if}
                    {#if student.certificateDate == null}
                        <td>------</td>
                        <td>------</td>
                    {:else}
                        <td>{new Date(student.certificateDate).toLocaleDateString("en-US")}</td>
                        <td>{student.certificateHours.toFixed(1)}</td>
                    {/if}
                    <td><button onclick={() => {wcfcId = student.wcfcId}}>Edit</button></td>
                </tr>
            {/if}
        {/each}
    </tbody>
</table>

<style>
    table, th {
        border: 1px solid;
        border-collapse: collapse;
        width: 100%;
    }
    td {
        text-align: center;
        padding: 5px;
        border: 1px solid;
    }
    .label {
        text-align: left;
        font-weight: bold;
    }
</style>