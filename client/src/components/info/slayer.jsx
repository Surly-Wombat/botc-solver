import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

import PlayerSelect from '../player-select';

export default function Slayer({ players, onChange }) {
    const [slayer, setSlayer] = useState("0");
    const [target, setTarget] = useState("1");
    const [died, setDied] = useState(false);

    useEffect(() => {
        onChange({ slayer: "0", target: "1", died: false, summary: `Slayer shot used by You on ${players[1]}, who does not die` });
    }, []);

    function handleSlayerChange(e) {
        setSlayer(e.target.value);
        onChange({ slayer: e.target.value, target, died, summary: `Slayer shot used by ${players[e.target.value]} on ${players[target]}, who ${died ? "dies": "does not die"}` });
    }

    function handleTargetChange(e) {
        setTarget(e.target.value);
        onChange({ slayer, target: e.target.value, died, summary: `Slayer shot used by ${players[slayer]} on ${players[e.target.value]}, who ${died ? "dies": "does not die"}` });
    }

    function handleDiedChange(e) {
        setDied(e.target.checked);
        onChange({ slayer, target, died: e.target.checked, summary: `Slayer shot used by ${players[slayer]} on ${players[target]}, who ${e.target.checked ? "dies": "does not die"}` });
    }

    return (
        <>
            <Form.Group>
                <Form.Label>Slayer</Form.Label>
                <PlayerSelect players={players} value={slayer} onChange={handleSlayerChange} />
            </Form.Group>
            <Form.Group>
                <Form.Label>Target</Form.Label>
                <PlayerSelect players={players} value={target} onChange={handleTargetChange} />
            </Form.Group>
            <Form.Group>
                <Form.Label>Died?</Form.Label>
                <Form.Check checked={died} onChange={handleDiedChange} />
            </Form.Group>
        </>
    )
}