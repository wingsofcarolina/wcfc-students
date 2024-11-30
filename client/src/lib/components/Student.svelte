<script>
    export let student;
</script>

<tr class="type">
    <td class="label">{student.lastName}, {student.firstName}</td>
    <td>{student.memberNumber}</td>
    {#if student.startDate == null}
        <td>------</td>
        <td>------</td>
    {:else}
        <td>{new Date(student.startDate).toLocaleDateString("en-US")}</td>
        <td>{student.startHours.toFixed(1)}</td>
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
</tr>

<style>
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
