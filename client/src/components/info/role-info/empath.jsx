import { useState, useEffect } from 'react';

import Form from 'react-bootstrap/Form';

export default function Empath({ onChange }) {
    const [neighbors, setNeighbors] = useState("0");

    useEffect(() => {
        onChange({ info: { neighbors: "0" }, summary: "0 neighbors are evil (Empath)" });
    }, []);

    function handleNeighborsChange(e) {
        setNeighbors(e.target.value);
        onChange({ info: { neighbors: e.target.value }, summary: `${e.target.value} neighbors are evil (Empath)` });
    }
    
    return (
        <>
        <Form.Group>
            <Form.Label>Evil Neighbors</Form.Label>
            <Form.Select value={neighbors} onChange={handleNeighborsChange}>
                <option value={0}>0</option>
                <option value={1}>1</option>
                <option value={2}>2</option>
            </Form.Select>
        </Form.Group>
        </>
    )
}